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
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;
import crawler.model.dto.CrawlingOption;
import crawler.model.dto.LoginInfo;
import crawler.model.dto.ProfileInfo;
import crawler.util.CrawlerUtils;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Crawler {

    public void startCrawling(LoginInfo loginInfo, CrawlingOption crawlingOption, CrawlerCallback crawlerCallback, String savePath) {
        CrawlerUtils crawlerUtils = new CrawlerUtils();

        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(false)
            );

            BrowserContext context = browser.newContext();
            Page page = context.newPage();

            try {
                page.navigate("https://www.instagram.com/");

                page.fill("input[name='username']", loginInfo.id());
                page.fill("input[name='password']", loginInfo.password());

                page.click("button[type='submit']");

                page.waitForSelector("[aria-label='홈']", new WaitForSelectorOptions().setTimeout(10000));

                page.waitForLoadState(LoadState.NETWORKIDLE);
                crawlerUtils.randomSleep(page, 3, 5);

//                Locator notNowButton = page.locator("div[role='button']").first();
//                notNowButton.waitFor(new Locator.WaitForOptions().setTimeout(60000));

                page.navigate("https://www.instagram.com/explore/tags/"+crawlingOption.keyword()+"/");
                page.waitForLoadState(LoadState.NETWORKIDLE);

                List<ProfileInfo> colectedProfile = new ArrayList<>();
                Set<String> collectedPostsUrl = new HashSet<>();
                int reloadCount = 0;

                while(collectedPostsUrl.size() < crawlingOption.dataCount()) {
                    if(reloadCount >= 5) {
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

                    for(Locator link : currentPageLinks) {
                        String href = link.getAttribute("href");

                        if (!collectedPostsUrl.contains(href)) {
                            collectedPostsUrl.add(href);
                            newFoundPageLinks.add(href);
                        }
                    }

                    if (newFoundPageLinks.isEmpty()) {
                        reloadCount++;
                    }
                    else {
                        reloadCount = 0;

                        for (String postUrlSuffix : newFoundPageLinks) {
                            if (colectedProfile.size() >= crawlingOption.dataCount()) {
                                break;
                            }

                            String postUrl = "https://www.instagram.com" + postUrlSuffix;
                            Page postPage = context.newPage();
                            Page profilePage = context.newPage();

                            try {
//                                postPage = context.newPage();
                                postPage.navigate(postUrl);
                                page.waitForLoadState(LoadState.NETWORKIDLE);
                                crawlerUtils.randomSleep(page, 3, 5);

                                Locator authorLink = postPage.locator("a[role='link']").first();
//                                authorLink.waitFor(new WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(5000));

                                String authorProfileUrl = authorLink.getAttribute("href");
                                String authorUsername = authorLink.innerText();

//                                if (authorProfileUrl.isEmpty()) {
//                                    continue;
//                                }

//                                profilePage = context.newPage();
                                profilePage.navigate("https://www.instagram.com"+authorProfileUrl, new NavigateOptions().setTimeout(10000));

                                profilePage.locator("section h2").waitFor(new WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(5000));

                                String follerCount = profilePage.locator("a[href$='/followers/'] span[title]").getAttribute("title");

                                Locator baseLocator = profilePage.locator("div[role='button'] span");
                                Locator moreButton = baseLocator.filter(new FilterOptions().setHasText("더 보기"));

                                if (moreButton.isVisible()) {
                                    moreButton.click();
                                }
                                String biography = profilePage.locator("div[role='button'] span").first().innerText();

                                colectedProfile.add(
                                    new ProfileInfo(authorUsername, follerCount, biography)
                                );

                                int progressPercent = (colectedProfile.size() / crawlingOption.dataCount()) * 100;
                                crawlerCallback.onProgress(progressPercent);

                            } catch (Exception e) {
                                crawlerCallback.onLog("처리 중 오류" + e);
                            } finally {
                                postPage.close();
                                profilePage.close();
                            }

                            crawlerUtils.randomSleep(page, 3, 5);
                        }
                    }
                }
                browser.close();

                ExportExcel exportExcel = new ExportExcel();
                exportExcel.exportProfilesToExcel(colectedProfile, savePath, crawlingOption.keyword());

            } catch (Exception e) {
                e.printStackTrace();
            }

        }
    }
}
