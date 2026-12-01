package com.hendisantika;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

/**
 * Created by IntelliJ IDEA.
 * Project : playwright-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Date: 10/27/23
 * Time: 15:48
 * To change this template use File | Settings | File Templates.
 */
public class BaseTests {
    protected SearchPage searchPage;
    private Playwright playwright;

    @BeforeClass
    public void setUp() {
        //Open a browser (supports Chromium (Chrome, Edge), Firefox, and Webkit (Safari));
        //headless by default, use -Dheadless=false to watch it locally
        playwright = Playwright.create();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        Browser browser = playwright
                .chromium()
                .launch(new BrowserType.LaunchOptions().setHeadless(headless));

        //A single browser tab
        Page page = browser.newPage();
        page.navigate("https://automationbookstore.dev/");
        searchPage = new SearchPage(page);
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        //closing Playwright also closes every browser it launched and stops the driver process
        if (playwright != null) {
            playwright.close();
        }
    }
}
