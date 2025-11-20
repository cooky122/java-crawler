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
                new BrowserType.LaunchOptions().setHeadless(true)
            );

            BrowserContext context = browser.newContext();
            Page page = context.newPage();

            try {
                page.navigate("https://www.instagram.com/accounts/login/");

                page.fill("input[name='username']", id);
                page.fill("input[name='password']", password);

                page.click("button[type='submit']");

                Locator notNowButton = page.locator("div[role='button']").first();
                notNowButton.waitFor(new Locator.WaitForOptions().setTimeout(60000)); // 60초 대기

                notNowButton.click();

                context.storageState(new BrowserContext.StorageStateOptions().setPath(Paths.get("instagram-session.json")));
                page.waitForTimeout(5000);

            } catch (Exception e) {
                throw new IllegalArgumentException("로그인 세션파일 생성 중 에러 발생");
            }
        }
    }
}
