# Microsoft Playwright - Java API

[![Java CI with Maven](https://github.com/hendisantika/playwright-java/actions/workflows/maven.yml/badge.svg)](https://github.com/hendisantika/playwright-java/actions/workflows/maven.yml)
![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
![Playwright](https://img.shields.io/badge/Playwright-1.65.1-2EAD33?logo=playwright)
![Cucumber](https://img.shields.io/badge/Cucumber-8.1.0-23D96C?logo=cucumber)

Microsoft has a new open source web automation tool, Playwright. It recently released support for Java. Here are example
tests that demonstrate how to use Playwright, including creating Page Objects and Cucumber (BDD) scenarios.

## Tech Stack

| Tool                     | Version |
|--------------------------|---------|
| Java (JDK)               | 25      |
| Maven                    | 3.9+    |
| Playwright for Java      | 1.65.1  |
| Cucumber (JUnit 4 / Java)| 8.1.0   |
| JUnit Jupiter / TestNG   | 6.1.3 / 7.12.0 |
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
    │   ├── BaseTests.java / SearchTests.java   # Page Object tests
    │   ├── junit/SimplePlaywrightTest.java     # plain JUnit test
    │   ├── cucumber/*Runner.java               # Cucumber runners
    │   └── stepdefinition/BookCartStepDefinition.java
    └── resources/features/*.feature            # Gherkin scenarios
```

## Things todo list

1. Clone this repository: `git clone https://github.com/hendisantika/playwright-java.git`
2. Navigate to the folder: `cd playwright-java`
3. Make sure JDK 25 is active: `java -version`
4. Run the tests and generate the report: `mvn clean verify`
5. Open your `target` folder. All the reports are there:
    - Cucumber JSON: `target/cucumber-result/json/`
    - Cucumber HTML report: `target/cucumber-report-html/`
    - Surefire reports: `target/surefire-reports/`

> Only `QuickSearchRunner` and `QuickLookupRunner` are run by `maven-surefire-plugin` (see `pom.xml`).

## CI/CD

GitHub Actions ([`.github/workflows/maven.yml`](.github/workflows/maven.yml)) builds the project with JDK 25 (Temurin) on
every push and pull request to `main`. On push, it also submits the Maven dependency graph to GitHub to improve
Dependabot alerts.

## Dependency Updates

[Dependabot](.github/dependabot.yml) checks for updates every day at 05:00 (Asia/Jakarta) for:

- **Maven**: grouped by `cucumber`, `jackson`, `junit` and `maven-plugins`, labelled `dependencies` + `java`.
- **GitHub Actions**: all actions grouped into a single PR, labelled `dependencies` + `github_actions`.
