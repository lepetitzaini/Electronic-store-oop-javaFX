# Electronic Store

## Run the application

Install JDK 17 or 21 and Maven. From the folder containing `pom.xml`, run

```sh
mvn javafx:run
```

The desktop application uses `src/dao/` for its own data. Startup seeds sample records.

## Automated tests

Run `mvn clean test` for the JUnit unit tests, or `mvn clean verify` for the full suite.

| Layer | What it exercises |
| --- | --- |
| Unit | Bill arithmetic, discount boundaries, stock changes and inventory counts |
| Integration | Checkout through both billing methods, receipts, reloaded cashier records, staff permissions and supplier replenishment |
| JavaFX workflow | Employee sign-in, a two-unit cart sale and receipt history, a manager receiving stock, and the administrator's expense report |

Surefire runs `*Test` and Failsafe runs `*IT`. The JavaFX cases use real controls with the headless Monocle toolkit. Each test starts with its own clean store contents under `target/store-tests/` because model constructors write files using relative paths.

Test results are in `target/surefire-reports/` and `target/failsafe-reports/`. JaCoCo combines both phases in `target/site/jacoco/index.html` (HTML) and `target/site/jacoco/jacoco.xml` (XML). The gates require 35% line and 25% branch coverage across the application, and 50% line and 40% branch coverage within the `model` package.

At fork commit `c1c5637`, the regression assertions expose incomplete stock deductions, invalid sales that affect stock or revenue, and cashier records lost during updates or expense reporting. A failed assertion fails the build and blocks release.

## Continuous integration and delivery

GitHub Actions builds and tests pull requests and branch pushes on JDK 17 and 21. Each run uploads the test and coverage reports. Successful builds also provide a Linux x86-64 archive containing the application and its JavaFX libraries. A pushed version tag matching `v*` publishes the verified archive to GitHub Releases after both JDK jobs pass.

To build the same distribution on Linux x86-64, run `mvn -Plinux-dist clean verify`. Extract `target/electronic-store-linux-x86_64.tar.gz` and launch `electronic-store/run.sh` in a graphical session with Java 17 or 21 on your path. The launcher stores application data under `${XDG_DATA_HOME:-$HOME/.local/share}/electronic-store`.

## Cashier checkout baseline

For a manual check on a fresh checkout, sign in with a seeded cashier account. Add an in-stock product twice, open the cart, create a bill and look for the receipt in the generated bills window. Compare the bill total with twice the displayed unit price.

In a model-level run of the same sale, a Keyboard priced at 100 started with 10 units. Passing two cart entries of one unit each to the cashier produced two receipt lines at 100, a total of 200 and a remaining in-memory stock of 8. This records the behavior before the checkout refactor.
