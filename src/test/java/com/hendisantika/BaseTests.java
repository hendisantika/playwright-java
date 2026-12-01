package com.hendisantika;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.net.URISyntaxException;
import java.net.URL;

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
    /**
     * By default the tests run against an offline stand-in of https://automationbookstore.dev/ bundled in
     * src/test/resources/automationbookstore/index.html, so they do not depend on a live third-party site.
     * Run against the live site with -Dbookstore.url=https://automationbookstore.dev/
     */
    private static final String BOOKSTORE_URL_PROPERTY = "bookstore.url";
    private static final String BOOKSTORE_FIXTURE = "/automationbookstore/index.html";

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
        page.navigate(bookstoreUrl());
        searchPage = new SearchPage(page);
    }

    private static String bookstoreUrl() {
        String url = System.getProperty(BOOKSTORE_URL_PROPERTY);
        if (url != null && !url.isBlank()) {
            return url;
        }
        URL fixture = BaseTests.class.getResource(BOOKSTORE_FIXTURE);
        if (fixture == null) {
            throw new IllegalStateException("Offline bookstore fixture " + BOOKSTORE_FIXTURE + " not found on the test classpath");
        }
        try {
            return fixture.toURI().toString();
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        //closing Playwright also closes every browser it launched and stops the driver process
        if (playwright != null) {
            playwright.close();
        }
    }
}
