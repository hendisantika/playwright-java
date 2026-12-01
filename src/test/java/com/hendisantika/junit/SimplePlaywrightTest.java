package com.hendisantika.junit;

import com.hendisantika.support.BookCartConfig;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.RecordVideoSize;
import org.junit.Test;
import org.junit.jupiter.api.DisplayName;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Created by IntelliJ IDEA.
 * Project : playwright-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Date: 10/27/23
 * Time: 16:02
 * To change this template use File | Settings | File Templates.
 */
public class SimplePlaywrightTest {
    // Test artifacts go under target/ so they are cleaned by "mvn clean" and never end up in the project root.
    private static final Path SCREENSHOTS_FOLDER = Paths.get("target", "screenshots");
    //  a path object that represents the folder where you want to save the videos.
    private static final Path EXECUTION_VIDEOS_FOLDER = Paths.get("target", "videos");

    private static BrowserType.LaunchOptions launchOptions() {
        // headless by default so the tests also run in CI; use -Dheadless=false to watch them locally
        return new BrowserType.LaunchOptions().setHeadless(BookCartConfig.headless());
    }

    private static void login(Page page) {
        page.getByText("Login").click();
        page.getByLabel("Username").fill("yuji");
        page.getByLabel("Password").fill("Yuji2023!");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions()
                .setName("Login")).last().click();
    }

    private static void searchAndOpen(Page page, String bookTitle) {
        page.getByPlaceholder("Search books or authors", new Page.GetByPlaceholderOptions()
                .setExact(false)).pressSequentially(bookTitle);
        page.getByRole(AriaRole.OPTION).first().click();
        page.getByAltText("Book cover image").click();
    }

    private static void screenshot(Page page, String prefix) {
        page.screenshot(new Page.ScreenshotOptions()
                .setPath(SCREENSHOTS_FOLDER.resolve(prefix + System.currentTimeMillis() + ".jpg")));
    }

    @Test
    @DisplayName("Test Case 1 - Tentang Login")
    public void loginPositiveTest() {
        // create playwright and browser instances; closing Playwright closes every browser it launched
        try (Playwright playwright = Playwright.create()) {
            Page page = playwright.chromium().launch(launchOptions()).newPage();

            //navigate to application
            page.navigate(BookCartConfig.url());

            //run the automation
            login(page);
            searchAndOpen(page, "The Hookup");
            assertThat(page.locator("app-book-card").filter(new Locator.FilterOptions().setHasText("The Hookup")))
                    .isVisible();

            //get final screenshot
            screenshot(page, "TEST CASE 1_");
        }
    }

    @Test
    @DisplayName("Test Case 2 - Add to Book Cart")
    public void add2BookCart() {
        try (Playwright playwright = Playwright.create()) {
            Page page = playwright.chromium().launch(launchOptions()).newPage();

            page.navigate(BookCartConfig.url());
            System.out.println("======================");
            Locator hp4Card = page.locator("app-book-card")
                    .filter(new Locator.FilterOptions().setHas(page.getByText("HP4", new Page.GetByTextOptions()
                            .setExact(true))));
            assertThat(hp4Card).isVisible();
            hp4Card.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Add to Cart")).click();

            assertThat(page.getByText("One Item added to cart")).isVisible();
            System.out.println("Ada lho ...!");
            System.out.println("======================");

            screenshot(page, "TEST CASE 2_");
        }
    }

    @Test
    @DisplayName("Test Case 3 - Save Video Test")
    public void saveVideoTest() throws IOException {
        Path originalVideoPath;
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(launchOptions());

            /*
            The BrowserContext object represents a separate browsing context within the browser, with its own
            cookies, cache and other state. Videos are recorded per context:
              setRecordVideoDir(): the folder where the videos should be saved.
              setRecordVideoSize(): the size of the recorded videos.
            Unfortunately, there is no option to give the file name, so it is renamed below.

            Use context.newPage() (not browser.newPage()) so the page belongs to the recording context.
             */
            BrowserContext context = browser.newContext(
                    new Browser.NewContextOptions().setRecordVideoDir(EXECUTION_VIDEOS_FOLDER)
                            .setRecordVideoSize(new RecordVideoSize(1280, 720))
            );
            System.out.println("Path: " + EXECUTION_VIDEOS_FOLDER.toAbsolutePath());

            Page page = context.newPage();
            //  This code instructs the page object to navigate to the specified URL
            page.navigate(BookCartConfig.url());
            System.out.println("======================");
            System.out.println(page.title());
            assertThat(page).hasTitle("BookCart");

            //run the automation
            login(page);
            searchAndOpen(page, "The Martian");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions()
                    .setName("Add to Cart")).last().click();

            assertThat(page.getByText("One Item added to cart")).isVisible();
            System.out.println("Ada lho ...!");
            System.out.println("======================");

            // The video is only written to disk once the page and its context are closed.
            page.close();
            context.close();
            originalVideoPath = page.video().path();
        }

        // There is a limitation in Playwright that the file name can't be given, so rename it with the class name.
        Path renamedVideo = EXECUTION_VIDEOS_FOLDER.resolve(
                getClass().getSimpleName() + "_" + System.currentTimeMillis() + ".webm");
        Files.move(originalVideoPath, renamedVideo);
        System.out.println("generated video path is-" + originalVideoPath);
        System.out.println("Renamed  video's new path is-" + renamedVideo);
    }
}
