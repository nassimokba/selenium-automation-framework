## Architecture decisions

### Webdriver

* Use a singleton in `WebdriverManager` just to make the whole flow work. Will be replaced by Spring-managed bean when
  DI is introduced — Spring components
  are singletons by default. _[Sept. 29, 2026]_
* Introduce a config management with `WebdriverConfig`.
* Inject `WebdriverConfig` into `WebdriverManager` via constructor injection, and have it pass the config to
  `WebdriverFactory` when creating the driver.
* Replace the individual parameters of `WebdriverFactory` with a single `WebdriverConfig` parameter.
* Drop request bodies capture because Selenium offers no supported API for them, and the previous approach depended on
  getBiDi (), which is deprecated for removal.

### Reporting

* Keep the Cucumber plugin unaware of reporting. The plugin updates the global execution context with what happened
  and then notifies a `ReportObserver`, which picks up finished scenarios and hands them to an `IReporter`. The
  context only holds state and does not notify anyone. _[Oct. 31, 2026, revised Dec. 4, 2026]_
* Dropped TestNG listeners because they duplicate the lifecycle the plugin already covers. _[Oct. 31, 2026]_
* Drop `createFeature` from `IReporter`. Scenarios are the unit reported. `Scenario` carries its `featureName`, and
  `ExtentReporter` groups scenarios under their feature internally, so callers don't manage feature state.
  _[Oct. 31, 2026]_
* No separate config class for Extent. The setup stays inside `ExtentReporter` until a second reporter or a
  configurable path makes extracting it worthwhile. _[Oct. 31, 2026]_
* Signal the start of the execution from `onTestCaseStarted`, not `onTestRunStarted`. The Spring context isn't
  available at run start, so the plugin fetches its beans on the first scenario only (guarded by
  `isReporterInitialized()`) and calls `onExecutionStarted()` once. _[Oct. 31, 2026, revised Dec. 4, 2026]_
* Attachments (screenshots and the console and network logs) are `Attachment` objects on `Scenario`, each with a name,
  a `MimeType` and its content as `byte[]`. Reporters read the content from memory instead of from files on disk, so
  each one can embed or copy it in whatever way it needs. _[Oct. 31, 2026]_
* Each run writes to its own timestamped folder under `output`, created once at the start of the execution by the
  consumer's `ReportConfigFactory`. _[Oct. 31, 2026, revised Dec. 4, 2026]_

### Allure

* Use the `AllureLifecycle` API directly instead of the `allure-cucumber` plugin. The official plugin hooks into
  Cucumber on its own, which would bypass the observer and the global execution context, so Allure would sit outside
  the architecture. Writing an `IReporter` implementation keeps both reporters fed from the same `Scenario` objects.
  _[Nov. 5, 2026]_
* Build each Allure result after the scenario ends, from the finished `Scenario`. Allure needs start and end times
  and a status for every result, so the domain objects carry that data instead of the reporter measuring it live (as
  Extent does). _[Nov. 5, 2026]_
* Build `fullName` and `historyId` from the feature name plus the scenario name, not from the scenario tag. Several
  outlines share the same tag (`@RB-102`), and a shared `historyId` makes Allure treat different scenarios as
  retries of one test. _[Nov. 5, 2026]_
* Use Allure 3, run through Node, instead of the Allure 2 CLI downloaded with Maven. The Node files (`package.json`,
  `package-lock.json`, `node_modules`) live together in `.node/`, with Allure pinned to an exact version, so the
  setup is reproducible on a developer machine and in CI.
* Keep two Allure configs: `allurerc.json` with history, for the final report of a run, and `allurerc.live.json`
  without history, regenerated after every scenario so progress is visible while the suite runs. Only the `allure2`
  plugin is enabled, which gives the classic Allure 2 UI.

### Project structure

* Split the framework into three projects: `test-automation-reporter`, `selenium-core` and the consumer (the tests).
  Dependencies point one way: consumer → core → reporter. Each project has its own `pom.xml` and sees only what it
  declares, so a coupling is a compile error and not a convention to remember. _[Dec. 4, 2026]_
* Turn the project into Maven modules first and let the compiler list every coupling, then extract each module into
  its own repo with `git filter-repo`. _[Dec. 4, 2026]_
* Publish `selenium-core` and `test-automation-reporter` to Maven Central instead of GitHub Packages, so anyone can
  consume them without a token. _[Dec. 4, 2026]_

### Reporting (decoupling)

* `Scenario` stores console and network errors as `List<String>`, already formatted by the core. The reporter used to
  import `ConsoleError` and `NetworkError` from the core, which made a cycle. _[Dec. 4, 2026]_
* Move `ReportObserver` to the consumer. The core only keeps the `ExecutionObserver` interface. The observer creates
  the report folders, so it decides the folder structure, and putting it in the core would force that structure on
  every consumer. _[Dec. 4, 2026]_
* The plugin updates `GlobalExecutionContext` first and then notifies the observer. The context only holds state.
  _[Dec. 4, 2026]_
* Make `ReportConfig` a plain class built with `@Builder`. The reporter defines a `ReportConfigFactory` interface and
  the consumer implements it. The reporter used to read property keys (`report.type`, `report.output.path`...) from a
  file that belongs to the consumer, a hidden contract that only failed at startup. _[Dec. 4, 2026]_
* Read the Allure config paths only when the report type is Allure. _[Dec. 4, 2026]_

### Logging and dependencies

* The libraries depend on `slf4j-api` only and log with `@Slf4j`. `logback-classic` and `logback.xml` live in the
  consumer, because a library shouldn't choose or configure the logging implementation. The `LoggerUtils` wrapper is
  removed. _[Dec. 4, 2026]_
* Lombok is `provided` in all three projects, and the consumer declares it itself. _[Dec. 4, 2026]_
* The core depends on `spring-context`, not on the Spring Boot test starter. All Cucumber artifacts use the same
  version. _[Dec. 4, 2026]_
* Allure, its Node setup and its config files belong to the consumer. _[Dec. 4, 2026]_
