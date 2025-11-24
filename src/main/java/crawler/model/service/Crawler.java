package crawler.model.service;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Locator.FilterOptions;
import com.microsoft.playwright.Locator.WaitForOptions;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Page.NavigateOptions;
import com.microsoft.playwright.Page.WaitForSelectorOptions;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;
import crawler.model.dto.CrawlingOption;
import crawler.model.dto.LoginInfo;
import crawler.model.dto.ProfileInfo;
import crawler.util.CrawlerUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Playwright를 사용하여 인스타그램 크롤링 작업을 수행하는 서비스 클래스입니다.
 * <p>
 * 이 클래스는 브라우저 초기화, 로그인, 해시태그 검색, 게시물 순회, 프로필 정보 수집,
 * 그리고 결과 엑셀 저장을 포함한 전체 크롤링 프로세스를 제어합니다.
 */
public class Crawler {
    CrawlerUtils crawlerUtils = new CrawlerUtils();

    /**
     * 주어진 로그인 정보와 크롤링 옵션을 바탕으로 크롤링 작업을 시작합니다.
     * <p>
     * 1. Playwright 브라우저를 실행하고 인스타그램에 로그인합니다.<br>
     * 2. 지정된 해시태그 검색 페이지로 이동합니다.<br>
     * 3. 게시물을 순회하며 프로필 정보를 수집합니다.<br>
     * 4. 수집된 데이터를 엑셀 파일로 내보냅니다.
     *
     * @param loginInfo 로그인 정보 저장 객체.
     * @param crawlingOption 수집할 키워드 및 목표 데이터 개수 등을 저장한 객체.
     * @param crawlerCallback 진행 상황 로그를 UI로 전달하기 위한 콜백 인터페이스.
     * @throws PlaywrightException 브라우저 실행 또는 탐색 중 오류가 발생한 경우.
     * @throws RuntimeException 엑셀 파일 저장 중 입출력 오류가 발생한 경우.
     */
    public void startCrawling(LoginInfo loginInfo, CrawlingOption crawlingOption,
                              CrawlerCallback crawlerCallback) {
        CrawlerUtils crawlerUtils = new CrawlerUtils();

        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(false)
            );

            BrowserContext context = browser.newContext();
            Page page = context.newPage();

            page.navigate("https://www.instagram.com/");

            page.fill("input[name='username']", loginInfo.id());
            page.fill("input[name='password']", loginInfo.password());

            page.click("button[type='submit']");

            page.waitForSelector("[aria-label='홈']",
                    new WaitForSelectorOptions().setTimeout(10000));

            page.waitForLoadState(LoadState.NETWORKIDLE);
            crawlerUtils.randomSleep(page, 3, 5);

            page.navigate("https://www.instagram.com/explore/tags/" + crawlingOption.keyword()
                    + "/");
            page.waitForLoadState(LoadState.NETWORKIDLE);

            List<ProfileInfo> colectedProfile = new ArrayList<>();

            collectProfileInfo(context, page, colectedProfile, crawlingOption, crawlerCallback);
            browser.close();

            ExportExcel exportExcel = new ExportExcel();
            exportExcel.exportProfilesToExcel(colectedProfile, crawlingOption.keyword());

        } catch (PlaywrightException e) {
            throw new PlaywrightException("Playwright 실행 오류: " + e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException("파일 입출력 오류: " + e.getMessage());
        }
    }

    /**
     * 해시태그 검색 결과 페이지에서 게시물을 순회하며 프로필 정보를 수집합니다.
     * <p>
     * 스크롤을 내려(End 키 입력) 새로운 게시물을 로드하고, 중복되지 않은 게시물 링크를 수집합니다.
     * 각 게시물의 작성자 프로필 페이지로 이동하여 사용자 이름, 팔로워 수, 프로필 설명을 추출합니다.
     * 목표 데이터 개수에 도달하거나, 더 이상 새로운 게시물이 로드되지 않을 때까지 반복합니다.
     *
     * @param context 새 페이지를 생성하기 위한 브라우저 컨텍스트.
     * @param page 현재 스크롤 및 탐색 중인 메인 페이지.
     * @param colectedProfile 수집된 프로필 정보를 저장할 리스트.
     * @param crawlingOption 수집할 키워드 및 목표 데이터 개수 등을 저장한 객체.
     * @param crawlerCallback 진행 상황 로그를 UI로 전달하기 위한 콜백 인터페이스.
     */
    private void collectProfileInfo(BrowserContext context, Page page,
                                    List<ProfileInfo> colectedProfile, CrawlingOption crawlingOption,
                                    CrawlerCallback crawlerCallback) {
        Set<String> collectedPostsUrl = new HashSet<>();
        int reloadCount = 0;

        while (collectedPostsUrl.size() < crawlingOption.dataCount()) {
            if (reloadCount >= 5) {
                break;
            }

            page.keyboard().press("End");
            page.waitForLoadState(LoadState.NETWORKIDLE);
            crawlerUtils.randomSleep(page, 3, 5);

            List<Locator> currentPageLinks = page.locator("a[href^='/p/']").all();
            List<String> newFoundPageLinks = new ArrayList<>();

            if (currentPageLinks.isEmpty()) {
                break;
            }

            for (Locator link : currentPageLinks) {
                String href = link.getAttribute("href");

                if (!collectedPostsUrl.contains(href)) {
                    collectedPostsUrl.add(href);
                    newFoundPageLinks.add(href);
                }
            }

            if (newFoundPageLinks.isEmpty()) {
                reloadCount++;
            } else {
                reloadCount = 0;

                for (String postUrlSuffix : newFoundPageLinks) {
                    if (colectedProfile.size() >= crawlingOption.dataCount()) {
                        break;
                    }

                    String postUrl = "https://www.instagram.com" + postUrlSuffix;
                    Page postPage = context.newPage();
                    Page profilePage = context.newPage();

                    try {
                        postPage.navigate(postUrl);
                        page.waitForLoadState(LoadState.NETWORKIDLE);
                        crawlerUtils.randomSleep(page, 3, 5);

                        Locator authorLink = postPage.locator("a[role='link']").first();

                        String authorProfileUrl = authorLink.getAttribute("href");
                        String authorUsername = authorLink.innerText();

                        profilePage.navigate(
                                "https://www.instagram.com" + authorProfileUrl,
                                new NavigateOptions().setTimeout(10000));

                        profilePage.locator("section h2")
                                .waitFor(new WaitForOptions()
                                        .setState(WaitForSelectorState.VISIBLE)
                                        .setTimeout(5000));

                        String follerCount = profilePage
                                .locator("a[href$='/followers/'] span[title]")
                                .getAttribute("title");

                        Locator baseLocator = profilePage.locator("div[role='button'] span");
                        Locator moreButton = baseLocator
                                .filter(new FilterOptions().setHasText("더 보기"));

                        if (moreButton.isVisible()) {
                            moreButton.click();
                        }
                        String biography = profilePage.locator("div[role='button'] span")
                                .first()
                                .innerText();

                        colectedProfile.add(
                                new ProfileInfo(authorUsername, follerCount, biography)
                        );

                        crawlerCallback.onLog(crawlingOption.dataCount() + "중 " + colectedProfile.size() + "개 처리\n");
                    } catch (Exception e) {
                        crawlerCallback.onLog("처리 중 오류" + e + "\n");
                    }

                    crawlerUtils.randomSleep(page, 3, 5);
                }
            }
        }
    }
}