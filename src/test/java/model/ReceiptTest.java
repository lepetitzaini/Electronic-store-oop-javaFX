package model;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReceiptTest {
    private Cashier cashier;
    private Item keyboard;

    @BeforeEach
    void setUp() throws IOException {
        Files.createDirectories(Path.of("src/dao"));
        cashier = new Cashier("Test", "Cashier", LocalDate.of(2000, 1, 1),
                1, "Test address", "C01", "test", "E01", "cashier", 0);
        keyboard = new Item("Keyboard", 60, 100, null, 10);
    }

    @Test
    void preparingABillDoesNotCreateAReceipt() {
        File directory = new File("src/dao");
        Set<String> filesBefore = Set.of(directory.list());

        new Bill(new ArrayList<>(List.of(keyboard)), new ArrayList<>(List.of(2)), cashier);

        assertEquals(filesBefore, Set.of(directory.list()));
    }

    @Test
    void singleItemCheckoutWritesAReceipt() throws IOException {
        Bill bill = cashier.createBillOneItem(keyboard, 2);

        List<String> lines = Files.readAllLines(bill.getFile().toPath());
        assertEquals("Total price: 200.0", lines.get(lines.size() - 1));
    }

    @Test
    void receiptListsEachItemAndTheTotal() throws IOException {
        Item mouse = new Item("Mouse", 10, 25, null, 5);

        Bill bill = cashier.createBill(new ArrayList<>(List.of(keyboard, mouse)),
                new ArrayList<>(List.of(2, 1)));

        assertEquals(List.of(
                String.valueOf(bill.getBillNumber()),
                "Cashier: TestCashier",
                "",
                " Item name: Keyboard Price:  100.0 Quantity:  2",
                " Item name: Mouse Price:  25.0 Quantity:  1",
                "Total price: 225.0"
        ), Files.readAllLines(bill.getFile().toPath()));
    }
}
