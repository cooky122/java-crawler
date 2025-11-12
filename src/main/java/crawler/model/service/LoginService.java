package crawler.model.service;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import java.nio.file.Paths;

public class LoginService {
    private final String id;
    private final String password;

    public LoginService(String idInput, String passwordInput) {
        validate(idInput, passwordInput);

        this.id = idInput;
        this.password = passwordInput;
    }

    public void validate(String idInput, String passwordInput) {
        if (idInput.isEmpty() || passwordInput.isEmpty()) {
            throw new IllegalArgumentException("아이디 또는 비밀번호를 입력해주세요.");
        }
    }

    public void createSessionFile() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(false)
            );
//                Browser browser = playwright.chromium().launch();
            BrowserContext context = browser.newContext();
            Page page = browser.newPage();

            try {
                System.out.println("인스타그램 로그인 페이지로 이동합니다...");
                page.navigate("https://www.instagram.com/accounts/login/");

                page.fill("input[name='username']", id);
                page.fill("input[name='password']", password);

                page.click("button[type='submit']");

                Locator notNowButton = page.locator("div[role='button']").first();
                notNowButton.waitFor(new Locator.WaitForOptions().setTimeout(60000)); // 60초 대기

                System.out.println("로그인 성공! '나중에 하기' 버튼 클릭 시도...");
                notNowButton.click();

                context.storageState(new BrowserContext.StorageStateOptions().setPath(Paths.get("instagram-session.json")));

                System.out.println("🎉 성공: 로그인 세션이 " + "instagram-session.json" + " 파일로 저장되었습니다.");

            } catch (Exception e) {
                System.out.println("로그인 또는 세션 저장 중 문제가 발생했습니다.");
                e.printStackTrace();
            }
        }
    }
}
