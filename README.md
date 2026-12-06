# Electronic Store

Electronic Store is a JavaFX desktop application for an electronics shop. Cashiers sell products and issue receipts, managers receive stock and supervise cashiers, and administrators manage staff and review financial reports.

This course project refactors checkout, cashier persistence, and product selection. The report documents the original design with UML diagrams and relates each change to the defect and regression test that motivated it. [Project report (PDF)](refactoring.pdf) · [LaTeX source](refactoring.tex) · [Original project at the baseline commit](https://github.com/martinvila22/Electronic-store-oop-javaFX/tree/b418b7261fc2eaf771df38afea6d92333793eb66)

## Run from source

Use a graphical desktop, JDK 17 or 21, and Apache Maven. From the directory containing `pom.xml`, run

```sh
mvn -version
mvn javafx:run
```

The first command shows the JDK Maven will use. Maven downloads the JavaFX libraries on the first build. The application creates its demo accounts and writes store data and receipts under `src/dao/`.

## Try a sale

1. Choose **Proceed**, then **User**. For the seeded cashier account, enter `Ckortez` in **Employee ID** and `emilio` in **Password**. Choose **Login**.
2. On the cashier dashboard, open **Add to Cart** and type `refrig` in the search box. Select **Refrigirator** (the spelling in the sample catalogue), priced at 420. Click **Add to Cart** twice, then close that window.
3. Open **View Cart**. The cart should contain two rows and show a total of **840**. Choose **Create Bill** and check the total on the bill.
4. On the dashboard, choose **Generate Bills** to see the receipt in the cashier's history. On a fresh store, selecting the same product in the dashboard now shows **38 units**, down from 40.

The other seeded dashboards are available from the same login screen.

| Role | Employee ID | Demo password | Example workflow |
| --- | --- | --- | --- |
| Manager | `Mderden` | `tajler` | Receive stock from a supplier |
| Administrator | `Admin` | `admin` | Add a cashier to an assigned sector or view expenses |

**Known limitation.** Startup adds the sample employees again on each launch. In a two-launch check, the cashier roster grew from 10 to 20 records. The completed sale, receipt, and updated stock were still available after restart.

## Run the tests

| Command | What it runs |
| --- | --- |
| `mvn clean test` | Unit tests for bills, discounts, stock, and product selection |
| `mvn clean verify` | Unit tests, persistence and receipt integration tests, headless JavaFX workflows, and coverage checks |

The five JavaFX workflows exercise a successful sale, correction of a rejected cart, manager restocking, cashier registration, and expense reporting. They run with Monocle and use isolated data under `target/store-tests/`. A graphical session is only required to launch the interactive application.

At commit `5267a93`, all **53 tests** passed on JDK 17 and 21. Of these, 21 are unit tests and 32 are integration tests, including the five JavaFX workflows. After a full build, open `target/site/jacoco/index.html` for coverage or inspect `target/surefire-reports/` and `target/failsafe-reports/` for individual test results. The build requires 35% line and 25% branch coverage overall, and 50% line and 40% branch coverage in the model package. [Verified build and artifacts](https://github.com/lepetitzaini/Electronic-store-oop-javaFX/actions/runs/47702286951)

