# Microsoft Playwright - Java API

[![Java CI with Maven](https://github.com/hendisantika/playwright-java/actions/workflows/maven.yml/badge.svg)](https://github.com/hendisantika/playwright-java/actions/workflows/maven.yml)
![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
![Playwright](https://img.shields.io/badge/Playwright-1.65.1-2EAD33?logo=playwright)
![Cucumber](https://img.shields.io/badge/Cucumber-8.1.0-23D96C?logo=cucumber)

[Playwright](https://playwright.dev/java/) is Microsoft's open source web automation tool, with official Java support.
These example tests show how to use it with Page Objects (TestNG), plain JUnit 4 tests and Cucumber (BDD) scenarios.

## Tech Stack

| Tool                     | Version |
|--------------------------|---------|
| Java (JDK)               | 25      |
| Maven                    | 3.9+    |
| Playwright for Java      | 1.65.1  |
| Cucumber (JUnit 4 / Java)| 8.1.0   |
| JUnit 4 (via cucumber-junit) | 4.13.2 |
| TestNG                   | 7.12.0  |
| Jackson (Cucumber JSON)  | 2.23.0  |
| maven-cucumber-reporting | 5.11.0  |

## Prerequisites

- JDK 25 (e.g. [Eclipse Temurin](https://adoptium.net/))
- Maven 3.9+
- Internet access. Playwright downloads its browsers automatically on the first run.

## Project Structure

```
src
├── main/java/com/hendisantika
│   ├── App1.java               # simple Playwright example
│   └── SearchPage.java         # Page Object
└── test
    ├── java/com/hendisantika
    │   ├── BaseTests.java / SearchTests.java   # Page Object tests (TestNG)
    │   ├── junit/SimplePlaywrightTest.java     # plain JUnit tests (login, add to cart, video recording)
    │   ├── junit/UItoAPITest.java              # UI login + API call against jakmall.com (needs credentials)
    │   ├── cucumber/*Runner*.java              # Cucumber runners
    │   ├── stepdefinition/BookCartStepDefinition.java
    │   └── support/BookCartConfig.java         # shared BookCart URL / headless settings
    └── resources
        ├── features/*.feature                  # Gherkin scenarios
        ├── bookcart/index.html                 # offline BookCart fixture
        └── automationbookstore/index.html      # offline Automation Bookstore fixture
```

## Getting Started

1. Clone this repository: `git clone https://github.com/hendisantika/playwright-java.git`
2. Navigate to the folder: `cd playwright-java`
3. Make sure JDK 25 is active: `java -version`
4. Run the tests and generate the report: `mvn clean verify`
5. Open your `target` folder. All the reports are there:
    - Cucumber JSON: `target/cucumber-result/json/`
    - Cucumber HTML report: `target/cucumber-report-html/`
    - Surefire reports: `target/surefire-reports/`
    - Screenshots: `target/screenshots/`
    - Recorded videos: `target/videos/`

`maven-surefire-plugin` (see `pom.xml`) runs the following tests by default, and a failing test fails the build:

| Test                                      | Framework | Target (default)                 |
|-------------------------------------------|-----------|----------------------------------|
| `QuickSearchRunner`, `QuickLookupRunner`  | Cucumber  | offline BookCart fixture         |
| `SimplePlaywrightTest`                    | JUnit 4   | offline BookCart fixture         |
| `SearchTests`                             | TestNG    | offline Automation Bookstore fixture |

The other tests can be run explicitly, e.g. `mvn test -Dtest=QuickLookupRunner2` or `mvn test -Dtest=UItoAPITest`.

## Offline Test Fixtures

The demo sites these tests were written for are third-party and can change or disappear. The public BookCart demo
(`https://bookcart.azurewebsites.net/`) has already been decommissioned. So by default the tests run against small
local pages that copy only the parts of each site the tests use. Tests and CI therefore need no access to those sites:

- [`bookcart/index.html`](src/test/resources/bookcart/index.html) stands in for
  [BookCart](https://github.com/AnkitSharma-007/BookCart). It provides the *Login* form (user `yuji` / `Yuji2023!`), the
  *Search books or authors* autocomplete, `app-book-card` results and *Add to Cart* with the
  "One Item added to cart" message.
- [`automationbookstore/index.html`](src/test/resources/automationbookstore/index.html) stands in for
  [Automation Bookstore](https://automationbookstore.dev/). It has the same 8 books, the `#searchBar` input and the
  jQuery Mobile filter behaviour: matching ignores case and checks the item text, and items that don't match get
  `ui-screen-hidden`.

Because the fixtures only copy what the tests use, a passing run shows the test code works. It does not show the real
site still behaves that way. To check that, point the tests at the live site with the properties below.

## Test Configuration

System properties (pass with `-D`):

| Property        | Default                        | Used by                                   | Description                                    |
|-----------------|--------------------------------|-------------------------------------------|------------------------------------------------|
| `headless`      | `true`                         | all browser tests                         | `false` opens a visible browser window          |
| `bookcart.url`  | offline BookCart fixture       | Cucumber runners, `SimplePlaywrightTest`  | URL of a real BookCart instance                 |
| `bookstore.url` | offline Bookstore fixture      | `SearchTests`                             | e.g. `https://automationbookstore.dev/`         |

```shell
# watch the tests run in a visible browser
mvn test -Dheadless=false

# run SearchTests against the live Automation Bookstore site
mvn test -Dtest=SearchTests -Dbookstore.url=https://automationbookstore.dev/

# run the BookCart tests against your own BookCart instance
mvn test -Dbookcart.url=http://localhost:4200/
```

> **Note:** `-Dbookcart.url` must point to a BookCart instance that is **already running**. `http://localhost:4200/`
> is only an example (the Angular dev server's default port). To run BookCart locally, follow the
> [BookCart README](https://github.com/AnkitSharma-007/BookCart): you need the .NET backend, the SQL Server
> database created from `DBScript`, and the Angular frontend. You also need a user `yuji` / `Yuji2023!`. If nothing is
> listening at that URL, the Cucumber runners and `SimplePlaywrightTest` fail with `net::ERR_CONNECTION_REFUSED`.
> `SearchTests` is not affected.

Environment variables:

| Variable           | Used by       | Description                                                      |
|--------------------|---------------|------------------------------------------------------------------|
| `JAKMALL_EMAIL`    | `UItoAPITest` | Jakmall account email                                            |
| `JAKMALL_PASSWORD` | `UItoAPITest` | Jakmall account password                                         |

`UItoAPITest` logs in to the real jakmall.com and is not part of the default suite. If these variables are not set,
it is skipped instead of failing. Never commit real credentials.

```shell
JAKMALL_EMAIL=you@example.com JAKMALL_PASSWORD=secret mvn test -Dtest=UItoAPITest
```

## CI/CD

GitHub Actions ([`.github/workflows/maven.yml`](.github/workflows/maven.yml)) runs `mvn -B package` with JDK 25 (Temurin)
on every push and pull request to `main`. This compiles the project and runs the default test suite against the offline
fixtures, and any failing test fails the workflow. CI stops at `package`, so the Cucumber HTML report, which is created
in the `verify` phase, is only generated locally with `mvn clean verify`. On push, the workflow also submits the Maven
dependency graph to GitHub to improve Dependabot alerts.

## Dependency Updates

[Dependabot](.github/dependabot.yml) checks for updates every day at 05:00 (Asia/Jakarta) for:

- **Maven**: grouped by `cucumber`, `jackson`, `junit` and `maven-plugins`, labelled `dependencies` + `java`.
- **GitHub Actions**: all actions grouped into a single PR, labelled `dependencies` + `github_actions`.
