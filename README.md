# TestJobs

Homework checking project for the QA Automation bootcamp at EPAM Training
Center. It serves two people at once: **students**, who implement homework
assignments and send them as pull requests, and **teachers**, who need every
submission checked the same way — style, build, and test run — without asking
"does it work on my machine?".

A pull request to `main` triggers [Homework checking](.github/workflows/pull_request_qg.yaml):
Checkstyle (the EPAM Training Center ruleset) runs first, then the default
test suite. A teacher can run any homework suite on demand with
[Profile homework check](.github/workflows/homework_check.yaml) — pick a Maven
profile, get an Allure report published to [GitHub Pages](https://komyagin.github.io/TestJobs/).

[![Homework checking](https://github.com/komyagin/TestJobs/actions/workflows/pull_request_qg.yaml/badge.svg)](https://github.com/komyagin/TestJobs/actions/workflows/pull_request_qg.yaml)

## Homeworks

Every homework is a package (`com.epam.tc.hwN`) with its own TestNG suite XML,
so a suite — and only that suite — is selected per check.

| Homework | Topic                                        | Stack                                |
| -------- | -------------------------------------------- | ------------------------------------ |
| hw2      | Selenium, locators, waits                    | TestNG, Selenium, AssertJ            |
| hw3      | Page Object, DataProvider                    | TestNG, Selenium, AssertJ            |
| hw4      | Page Object architecture, listeners          | TestNG, Selenium, Allure             |
| hw5      | BDD                                          | Cucumber, TestNG, Selenium           |
| hw6      | Remote WebDriver over Selenium Grid          | TestNG, Selenium Grid, Allure        |
| hw7      | Framework-based pages                        | JDI Light, TestNG                    |

(hw1 was the plain-JUnit/TestNG calculator exercise; it was removed from this
repository when the course moved on.)

All UI homeworks run against the public demo site
[JDI Testing](https://jdi-testing.github.io/jdi-light/index.html) in headless
Chrome, so no local application is needed.

## Running a homework locally

Requirements: JDK 17+, Chrome. The WebDriver binary is resolved automatically
by [Selenium Manager](https://www.selenium.dev/documentation/selenium_manager/)
(shipped with Selenium 4.6+) — with one exception: hw7 runs on JDI Light, which
reads `webdriver.chrome.driver` itself, so give it the path explicitly:
`mvn clean install -Phw7-test-suite -Dwebdriver.chrome.driver=<path>`. The CI
workflow does that automatically from the runner image.

```bash
mvn clean install -Phw3-all-exercises-test-suite
```

Available profiles:

| Profile                        | Runs                          |
| ------------------------------ | ----------------------------- |
| `hw2-all-exercises-test-suite` | hw2, both exercises           |
| `hw2-exercise1-test-suite`     | hw2, exercise 1               |
| `hw2-exercise2-test-suite`     | hw2, exercise 2 (**default**) |
| `hw3-all-exercises-test-suite` | hw3, both exercises           |
| `hw3-exercise1-test-suite`     | hw3, exercise 1               |
| `hw3-exercise2-test-suite`     | hw3, exercise 2               |
| `hw4-all-exercises-test-suite` | hw4                           |
| `hw5-all-exercises-test-suite` | hw5 (Cucumber features)       |
| `hw6-all-exercises-test-suite` | hw6 — needs a grid, see below |
| `hw7-test-suite`               | hw7 (JDI Light)               |

Without a `-P` flag the default suite runs, which is what CI runs on every pull
request.

One suite is red on purpose. `hw4-all-exercises-test-suite` includes
`Exercise1FailedTest`, which calls `softAssertions.fail("Manually failed")` so
that the Allure report shows what a failing test looks like. When a student's
hw4 comes back failed, check that this is the only failure before digging.

### Homework 6 and Selenium Grid

hw6 drives the browser through a Selenium Grid instead of a local driver. The
hub URL is read from `-Dselenium.grid.url=...`, then `SELENIUM_GRID_URL`, and
defaults to `http://localhost:4444/wd/hub`. Start a local grid:

```bash
docker compose up -d
mvn clean install -Phw6-all-exercises-test-suite
```

## For students

1. Create a branch from `main`, implement the homework package.
2. Open a pull request to `main` — CI checks style and runs the default suite.
3. The teacher runs your homework's profile and posts the Allure report link
   in the PR discussion.

Style violations fail the build before tests even start: run `mvn validate`
locally to see them early. The ruleset is the shared
[EPAM Training Center Checkstyle config](https://github.com/DmitryKhodakovsky/epam-training-center-code-checkers-configurations).

## Tech notes

- Java 17, TestNG 7, Selenium 4, Cucumber 8, JDI Light 1.4, Allure 2.
- Surefire is pinned to 3.5.x on purpose: 3.6 dropped `suiteXmlFiles`, and the
  whole per-homework suite selection is built on it.
- Checkstyle is pinned to the 12.x line: 13.0.0 and newer are compiled for
  Java 21, so they fail to load on the JDK this course builds with.
- Allure stays on 2.x: the report is published by
  [simple-elf/allure-report-action](https://github.com/simple-elf/allure-report-action),
  which still ships the Allure 2 commandline, so Allure 3 results would have no
  generator on the other side.
- Selenium comes with one odd dependency, `selenium-opera-driver` 4.4.0: JDI
  Light 1.4.4 (hw4, hw7) instantiates `OperaOptions` while it initializes, and
  the artifact that carried it was removed from Selenium after 4.4.0. The jar is
  there for that one class; no Opera driver is ever started.
- Allure results land in `target/allure-results`; the on-demand workflow
  publishes them to the `gh-pages` branch. Only the newest report is kept at
  [komyagin.github.io/TestJobs](https://komyagin.github.io/TestJobs) (the index
  redirects to it), with the trend of previous runs inside the report — a link
  to a specific run number stops working once a newer check has published.

## License

MIT — see [LICENSE](LICENSE).
