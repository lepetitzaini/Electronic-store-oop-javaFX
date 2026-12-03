package model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReceiptTest {
    @Test
    void receiptListsEachItemAndTheTotal() throws IOException {
        Files.createDirectories(Path.of("src/dao"));
        Cashier cashier = new Cashier("Test", "Cashier", LocalDate.of(2000, 1, 1),
                1, "Test address", "C01", "test", "E01", "cashier", 0);
        Item keyboard = new Item("Keyboard", 60, 100, null, 10);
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
