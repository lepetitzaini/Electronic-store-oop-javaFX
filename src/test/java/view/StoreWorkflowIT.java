package view;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import main.Main;
import model.Administrator;
import model.Cashier;
import model.Item;
import model.Manager;
import model.Sector;
import model.Supplier;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import support.StoreFixture;

import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

class StoreWorkflowIT extends StoreFixture {
    @BeforeAll
    static void startJavaFx() throws InterruptedException {
        CountDownLatch ready = new CountDownLatch(1);
        Platform.startup(() -> {
            Platform.setImplicitExit(false);
            ready.countDown();
        });
        assertTrue(ready.await(20, SECONDS), "JavaFX startup");
    }

    @AfterEach
    void closeWindows() throws Exception {
        onFxThread(() -> {
            List.copyOf(Window.getWindows()).forEach(Window::hide);
            return null;
        }).get(20, SECONDS);
    }

    @AfterAll
    static void stopJavaFx() {
        Platform.exit();
    }

    @Test
    void cashierCanSignInSellTwoUnitsAndReadTheirReceipt() throws Exception {
        seedKeyboardStock(2);

        onFxThread(() -> {
            Stage main = signIn("C01");
            Stage cart = openCartWithTwoKeyboards(main);
            assertEquals(2, ((ListView<?>) cart.getScene().lookup(".list-view")).getItems().size());
            button(cart, "Create Bill").fire();
            assertTrue(labels(window("Create Bill")).contains("Total: $200.0"));
            button(main, "Generate Bills").fire();
            var history = (ListView<?>) window("All Generated Bills").getScene().lookup(".list-view");
            assertEquals(2, history.getItems().stream()
                    .filter(row -> row.toString().contains("Keyboard")).count());
            return null;
        }).get(20, SECONDS);

        Cashier saved = savedCashier();
        assertEquals(1, saved.getBillsCount());
        assertEquals(0, saved.getItem().get(0).getQuantity());
        assertEquals(200, saved.getTotalAmountWon(), 0.0001);
        var receipt = saved.getbills().get(0).getFile().toPath();
        assertTrue(Files.readAllLines(receipt).contains("Total price: 200.0"));
    }

    @Test
    void cashierCanCorrectTheCartAfterAnInsufficientStockError() throws Exception {
        seedKeyboardStock(1);

        onFxThread(() -> {
            Stage cart = openCartWithTwoKeyboards(signIn("C01"));
            ListView<?> rows = (ListView<?>) cart.getScene().lookup(".list-view");
            button(cart, "Create Bill").fire();

            Stage error = window("Checkout failed");
            assertTrue(labels(error).contains("Insufficient stock for Keyboard."));
            assertEquals(2, rows.getItems().size());
            assertEquals(0, savedCashier().getBillsCount());
            assertTrue(receipts().isEmpty());
            error.close();

            rows.getSelectionModel().select(1);
            button(cart, "Remove Item").fire();
            button(cart, "Create Bill").fire();
            assertTrue(labels(window("Create Bill")).contains("Total: $100.0"));
            return null;
        }).get(20, SECONDS);

        Cashier saved = savedCashier();
        assertEquals(1, saved.getBillsCount());
        assertEquals(0, saved.getItem().get(0).getQuantity());
        assertEquals(1, receipts().size());
    }

    @Test
    void managerCanReceiveStockAndRecordItsPurchaseCost() throws Exception {
        Supplier supplier = new Supplier(true, "Fixture supplier");
        Item cable = new Item("Cable", 4, 10, supplier, 1);
        new Manager("Test", "Manager", LocalDate.of(1990, 1, 1), 1,
                "Test address", "M01-employee", "M01", "test", "Manager", 100,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(List.of(supplier)),
                new ArrayList<>(List.of(cable)));

        onFxThread(() -> {
            Stage main = signIn("M01");
            assertEquals("Manager Dashboard", main.getTitle());
            button(main, "Supply the Store").fire();
            Stage order = window("Supply the Store");
            var fields = order.getScene().getRoot().lookupAll(".text-field").stream()
                    .map(TextField.class::cast).toList();
            fields.stream().filter(f -> "Enter Item name".equals(f.getPromptText()))
                    .findFirst().orElseThrow().setText("Cable");
            fields.stream().filter(f -> "Enter the product's quantity".equals(f.getPromptText()))
                    .findFirst().orElseThrow().setText("2");
            button(order, "Submit").fire();
            return null;
        }).get(20, SECONDS);
        var managers = records("managers.dat", Manager.class);
        assertEquals(1, managers.size());
        assertEquals(3, managers.get(0).getItems().get(0).getQuantity());
        assertEquals(8, managers.get(0).getTotalAmountSpent(), 0.0001);
    }

    @Test
    void administratorCanCreateACashierFromAnAssignedSector() throws Exception {
        Supplier supplier = new Supplier(true, "Fixture supplier");
        Item keyboard = new Item("Keyboard", 60, 100, supplier, 3);
        Sector peripherals = new Sector(new ArrayList<>(List.of(keyboard)), "Peripherals",
                new int[]{3}, new ArrayList<>(List.of(supplier)));
        Sector accessories = new Sector(new ArrayList<>(), "Accessories", new int[]{}, new ArrayList<>());
        new Administrator("Test", "Admin", LocalDate.of(1990, 1, 1),
                1, "Test address", "A01", "test", "A01-employee", "Administrator", 100,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(List.of(accessories, peripherals)));
        Files.delete(DATA.resolve("sectors.dat"));

        // Add Cashier uses showAndWait(). Submit the form in its nested event loop.
        var add = onFxThread(() -> {
            Stage dashboard = signIn("A01");
            assertEquals("Administrator Dashboard", dashboard.getTitle());
            button(dashboard, "Add Cashier").fire();
            return null;
        });
        onFxThread(() -> {
            Stage form = window("Add New Cashier");
            try {
                var fields = Map.of(
                        "First Name:", "Taylor", "Last Name:", "Morgan",
                        "Phone Number:", "123456789", "Address:", "Test address",
                        "Cashier ID:", "C42", "Password:", "test",
                        "Employee ID:", "C42-employee", "Salary:", "100",
                        "Sector", "Unassigned");
                fields.forEach((label, value) -> labeledTextField(form, label).setText(value));
                ((DatePicker) form.getScene().lookup(".date-picker")).setValue(LocalDate.of(2000, 1, 1));
                button(form, "Submit").fire();
                Stage alert = window("Unknown sector");
                try {
                    assertTrue(form.isShowing(), "the form should stay open for corrections");
                    assertFalse(Files.exists(DATA.resolve("cashiers.dat")), "invalid form must not save a cashier");
                } finally {
                    alert.close();
                }

                labeledTextField(form, "Sector").setText("Peripherals");
                button(form, "Submit").fire();
                assertFalse(form.isShowing(), "valid cashier form should close after saving");
            } finally {
                form.close();
            }
            return null;
        }).get(20, SECONDS);
        add.get(20, SECONDS);

        Cashier saved = savedCashier();
        assertTrue(saved.logIn("C42", "test"));
        assertEquals("Peripherals", saved.getSector().getSectorName());
        assertEquals(List.of("Keyboard"), saved.getItem().stream().map(Item::getItemName).toList());
        assertEquals(3, saved.getItem().get(0).getQuantity());
        var administrators = records("administrators.dat", Administrator.class);
        assertEquals(List.of("C42"),
                administrators.get(0).getCashiers().stream().map(Cashier::getCashierId).toList());
    }

    @Test
    void viewingExpensesShowsBothSalariesAndLeavesTheCashierFileIntact() throws Exception {
        Cashier first = cashier("C01");
        Cashier second = cashier("C02");
        new Administrator("Test", "Admin", LocalDate.of(1990, 1, 1),
                1, "Test address", "A01", "test", "A01-employee", "Administrator", 100,
                new ArrayList<>(), new ArrayList<>(List.of(first, second)), new ArrayList<>());
        var file = DATA.resolve("cashiers.dat");
        byte[] before = Files.readAllBytes(file);
        // The report uses showAndWait(), so inspect and close it in the nested FX event loop.
        var show = onFxThread(() -> {
            Stage main = signIn("A01");
            assertEquals("Administrator Dashboard", main.getTitle());
            button(main, "Show expenses Reports").fire();
            return null;
        });
        List<String> figures = onFxThread(() -> {
            Stage report = window("Monthly expenses :");
            try {
                return labels(report);
            } finally {
                report.close();
            }
        }).get(20, SECONDS);
        show.get(20, SECONDS);
        assertTrue(figures.contains("200.0"), "total for the two cashier salaries");
        assertArrayEquals(before, Files.readAllBytes(file), "viewing a report rewrote cashier records");
    }

    private static void seedKeyboardStock(int stock) {
        Supplier supplier = new Supplier(true, "Fixture supplier");
        Item keyboard = new Item("Keyboard", 60, 100, supplier, stock);
        Sector sector = new Sector(new ArrayList<>(List.of(keyboard)), "Peripherals",
                new int[]{stock}, new ArrayList<>(List.of(supplier)));
        cashier("C01", keyboard).setSector(sector);
    }

    private static Stage openCartWithTwoKeyboards(Stage dashboard) {
        assertEquals("Cashier Dashboard", dashboard.getTitle());
        button(dashboard, "Add to Cart").fire();
        Stage picker = window("Add to Cart");
        ListView<?> products = (ListView<?>) picker.getScene().lookup(".list-view");
        assertTrue(products.getItems().get(0).toString().contains("Keyboard"));
        products.getSelectionModel().select(0);
        button(picker, "Add to Cart").fire();
        button(picker, "Add to Cart").fire();
        picker.close();
        button(dashboard, "View Cart").fire();
        return window("View Cart");
    }

    private static Stage signIn(String id) {
        Stage main = new Stage();
        new Main().start(main);
        button(main, "Proceed").fire();
        button(main, "User").fire();
        assertEquals("Employee Login", main.getTitle());
        main.getScene().getRoot().lookupAll(".text-field").stream().map(TextField.class::cast)
                .filter(field -> !(field instanceof PasswordField)).findFirst().orElseThrow().setText(id);
        ((PasswordField) main.getScene().lookup(".password-field")).setText("test");
        button(main, "Login").fire();
        return main;
    }

    private static <T> FutureTask<T> onFxThread(Callable<T> action) {
        FutureTask<T> result = new FutureTask<>(action);
        Platform.runLater(result);
        return result;
    }

    private static Button button(Stage stage, String text) {
        return stage.getScene().getRoot().lookupAll(".button").stream().map(Button.class::cast)
                .filter(button -> text.equals(button.getText())).findFirst()
                .orElseThrow(() -> new AssertionError("Missing button " + text + " in " + stage.getTitle()));
    }

    private static TextField labeledTextField(Stage stage, String caption) {
        GridPane form = (GridPane) stage.getScene().getRoot();
        Label label = form.getChildren().stream().filter(Label.class::isInstance).map(Label.class::cast)
                .filter(candidate -> caption.equals(candidate.getText().trim())).findFirst()
                .orElseThrow(() -> new AssertionError("Missing label " + caption));
        return form.getChildren().stream().filter(TextField.class::isInstance).map(TextField.class::cast)
                .filter(field -> Objects.equals(GridPane.getRowIndex(label), GridPane.getRowIndex(field)))
                .findFirst().orElseThrow(() -> new AssertionError("Missing field for " + caption));
    }

    private static Stage window(String title) {
        return Window.getWindows().stream().filter(Stage.class::isInstance).map(Stage.class::cast)
                .filter(stage -> title.equals(stage.getTitle())).findFirst()
                .orElseThrow(() -> new AssertionError("Missing window " + title));
    }

    private static List<String> labels(Stage stage) {
        return stage.getScene().getRoot().lookupAll(".label").stream().map(Label.class::cast)
                .map(Label::getText).map(String::trim).toList();
    }
}
