# selenium-automation-framework

> 🚧 Work in progress — actively being built and documented.

UI test automation framework built with Selenium, Spring and Cucumber.

**Application under test:** [Restful Booker](https://automationintesting.online)

## Tech stack

- [Selenium WebDriver](https://www.selenium.dev/)
- [Spring Framework](https://spring.io/projects/spring-framework)
- [Cucumber](https://cucumber.io/)
- [TestNG](https://testng.org/)
- [Maven](https://maven.apache.org/)
- [Allure Report 3](https://allurereport.org/)
- [Extent Reports](https://extentreports.com/)
- [GitHub Actions](https://github.com/features/actions)

## Running locally

**Prerequisites:** JDK, Maven, Node.js, Firefox, Chrome or Edge (the browser is set in `config.properties`).

**One-time setup** (installs the pinned Allure version):

```bash
cd .node
npm install
```

**Run the tests:**

```bash
# Run all features
mvn test -Dtest=AllFeaturesRunner
mvn test -Dtest=BookingFeatureRunner
mvn test -Dtest=LoginFeatureAllRunner

# Run a single feature file 
mvn test -Dtest=AllFeaturesRunner -Dcucumber.features=src/test/resources/features/login.feature
mvn test -Dtest=AllFeaturesRunner -Dcucumber.features=src/test/resources/features/create_booking.feature

# Run scenarios by tag
mvn test -Dtest=AllFeaturesRunner -Dcucumber.filter.tags="@login"
mvn test -Dtest=AllFeaturesRunner -Dcucumber.filter.tags="@create_booking"
```

## Reports

The reporter is selected in `config.properties` (`report.type=allure` or `extent`).

**Allure:**

HTML report is generated automatically while the tests run and
refreshed after each scenario. When the run ends, the framework prints the command to open it:

```bash
.node/node_modules/.bin/allure open "reports/<timestamp>_allure"
```

Run history (trends, flaky and new tests) is stored in `.allure/history.jsonl`,
which gains one line per run. Keep that file between runs to keep the history.

**ExtentReports:**

Each test run generates an HTML report in a timestamped folder under the path set by `report.output.path` in
`config.properties`. It is refreshed after every scenario, so you can watch it grow.

## Author

**Nassim Oufighou Okba** — [LinkedIn](https://linkedin.com/in/nassim-oufighou)

## License

MIT © Nassim Oufighou Okba