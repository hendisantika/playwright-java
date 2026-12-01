package com.hendisantika.support;

import java.net.URISyntaxException;
import java.net.URL;

/**
 * Created by IntelliJ IDEA.
 * Project : playwright-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 01/12/26
 * Time: 13.06
 */
public final class BookCartConfig {

    /**
     * The public BookCart demo (https://bookcart.azurewebsites.net/) has been decommissioned, so by default tests run
     * against an offline stand-in bundled in src/test/resources/bookcart/index.html.
     * Override with -Dbookcart.url=&lt;url&gt; to run against a real BookCart instance.
     */
    public static final String URL_PROPERTY = "bookcart.url";

    /**
     * Browsers run headless by default so tests work in CI; use -Dheadless=false to watch them locally.
     */
    public static final String HEADLESS_PROPERTY = "headless";

    private static final String FIXTURE = "/bookcart/index.html";

    private BookCartConfig() {
    }

    public static String url() {
        String url = System.getProperty(URL_PROPERTY);
        if (url != null && !url.isBlank()) {
            return url;
        }
        URL fixture = BookCartConfig.class.getResource(FIXTURE);
        if (fixture == null) {
            throw new IllegalStateException("Offline BookCart fixture " + FIXTURE + " not found on the test classpath");
        }
        try {
            return fixture.toURI().toString();
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean headless() {
        return Boolean.parseBoolean(System.getProperty(HEADLESS_PROPERTY, "true"));
    }
}
