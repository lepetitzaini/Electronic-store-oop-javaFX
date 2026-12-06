package model;

import support.StoreFixture;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReceiptIT extends StoreFixture {
    private Cashier cashier;
    private Item keyboard;

    @BeforeEach
    void setUp() {
        keyboard = new Item("Keyboard", 60, 100, null, 10);
        cashier = cashier("C01", keyboard);
    }

    @Test
    void preparingABillDoesNotCreateAReceipt() throws IOException {
        var filesBefore = receipts();

        new Bill(new ArrayList<>(List.of(keyboard)), new ArrayList<>(List.of(2)), cashier);

        assertEquals(filesBefore, receipts());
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
