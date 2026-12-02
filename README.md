# Electronic Store

## Run the application

Install a JDK (17 or 21) and Maven. From the folder containing `pom.xml`, run:

```sh
mvn clean test
mvn javafx:run
```

The first command runs six JUnit cases for bill totals and discounts. Maven runs them in `target/` because the existing model writes data files even when a test creates an object. The desktop application uses `src/dao/` for its own data. Startup seeds sample records.

## Cashier checkout baseline

For a manual check on a fresh checkout, sign in with a seeded cashier account. Add an in-stock product twice, open the cart, create a bill and look for the receipt in the generated bills window. Compare the bill total with twice the displayed unit price.

In a model-level run of the same sale, a Keyboard priced at 100 started with 10 units. Passing two cart entries of one unit each to the cashier produced two receipt lines at 100, a total of 200 and a remaining in-memory stock of 8. This records the behavior before the checkout refactor.
