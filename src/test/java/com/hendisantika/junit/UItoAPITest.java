package com.hendisantika.junit;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.RequestOptions;
import org.junit.Test;

import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assume.assumeTrue;

/**
 * Created by IntelliJ IDEA.
 * Project : playwright-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Date: 10/27/23
 * Time: 16:18
 * To change this template use File | Settings | File Templates.
 */
public class UItoAPITest {
    /**
     * Jakmall credentials are read from the environment so they are never committed, e.g.
     * {@code JAKMALL_EMAIL=you@example.com JAKMALL_PASSWORD=secret mvn test -Dtest=UItoAPITest}.
     * The test is skipped when they are not set.
     */
    private static final String EMAIL_ENV = "JAKMALL_EMAIL";
    private static final String PASSWORD_ENV = "JAKMALL_PASSWORD";

    private static final Path ARTIFACTS_FOLDER = Paths.get("target");

    private static String env(String name) {
        String value = System.getenv(name);
        assumeTrue(name + " environment variable is not set; skipping Jakmall test",
                value != null && !value.isBlank());
        return value;
    }

    @Test
    public void runSimpleAPI() {
        String email = env(EMAIL_ENV);
        String password = env(PASSWORD_ENV);

        // create playwright and browser instances; headless by default, use -Dheadless=false to watch locally
        try (Playwright playwright = Playwright.create()) {
            boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(headless));
            BrowserContext browserContext = browser.newContext();
            Page page = browserContext.newPage();

            //navigate to application
            page.navigate("https://www.jakmall.com/login");

            //run the login automation
            page.getByLabel("Email").fill(email);
            page.getByLabel("Password").fill(password);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions()
                    .setName("Login")).last().click();

            APIResponse response = browserContext.request().get("https://www.jakmall.com/cart/header",
                    RequestOptions.create()
                            .setHeader("x-requested-with", "XMLHttpRequest")
            );

            System.out.println("======================");
            System.out.println(response.text());
            System.out.println("Ada lho ...!");
            System.out.println("======================");

            Path screenshotPath = ARTIFACTS_FOLDER.resolve("screenshots")
                    .resolve("TEST CASE 3_" + System.currentTimeMillis() + ".jpg");
            page.screenshot(new Page.ScreenshotOptions().setPath(screenshotPath));

            // Start tracing before creating / navigating a page.
            browserContext.tracing().start(new Tracing.StartOptions()
                    .setScreenshots(true)
                    .setSnapshots(true)
                    .setSources(true));

            page.navigate("https://playwright.dev");

            // Stop tracing and export it into a zip archive.
            browserContext.tracing().stop(new Tracing.StopOptions()
                    .setPath(ARTIFACTS_FOLDER.resolve("trace.zip")));
        }
    }
}
