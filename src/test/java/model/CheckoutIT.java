package model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import support.StoreFixture;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CheckoutIT extends StoreFixture {
    enum Entry { CART_ROWS, GROUPED_LINE, SINGLE_ITEM }
    enum InvalidInput { NULL_ITEMS, NULL_QUANTITIES, MISSING_QUANTITY, EMPTY_CART, NULL_SINGLE_ITEM }

    @ParameterizedTest
    @EnumSource(Entry.class)
    void sellingTheLastTwoUnitsRecordsOneSaleAndDeductsBoth(Entry entry) throws Exception {
        Item item = new Item("Keyboard", 60, 100, null, 2);
        Cashier seller = cashier("C01", item);
        Bill bill = switch (entry) {
            case CART_ROWS -> seller.createBill(new ArrayList<>(List.of(item, item)),
                    new ArrayList<>(List.of(1, 1)));
            case GROUPED_LINE -> sellOneLine(seller, item, 2);
            case SINGLE_ITEM -> seller.createBillOneItem(item, 2);
        };

        Cashier saved = savedCashier();
        assertAll(
                () -> assertSaleState(seller, 0, 1, 200),
                () -> assertSaleState(saved, 0, 1, 200),
                () -> assertEquals(200, bill.getTotalAmountOfBill(), 0.0001),
                () -> assertEquals(bill.getBillNumber(), saved.getbills().get(0).getBillNumber()),
                () -> assertEquals(Set.of(bill.getFile().toPath()), receipts())
        );
    }

    @Test
    void insufficientStockAcrossCartRowsPreservesAnEarlierSale() throws Exception {
        Item item = new Item("Keyboard", 60, 100, null, 2);
        Cashier seller = cashier("C01", item);
        Bill earlier = sellOneLine(seller, item, 1);
        var receipt = earlier.getFile().toPath();
        var originalText = Files.readString(receipt);

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () ->
                        seller.createBill(new ArrayList<>(List.of(item, item)), new ArrayList<>(List.of(1, 1)))),
                () -> assertSaleState(seller, 1, 1, 100),
                () -> assertSaleState(savedCashier(), 1, 1, 100),
                () -> assertEquals(Set.of(receipt), receipts()),
                () -> assertEquals(originalText, Files.readString(receipt))
        );
    }

    @ParameterizedTest(name = "{0}, requested quantity {1} with one in stock")
    @CsvSource({"GROUPED_LINE, -1", "GROUPED_LINE, 0", "GROUPED_LINE, 2",
                "SINGLE_ITEM, -1", "SINGLE_ITEM, 0", "SINGLE_ITEM, 2"})
    void invalidQuantitiesLeaveNoSale(Entry entry, int quantity) throws Exception {
        Item item = new Item("Keyboard", 60, 100, null, 1);
        Cashier seller = cashier("C01", item);
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> {
                    if (entry == Entry.SINGLE_ITEM) {
                        seller.createBillOneItem(item, quantity);
                    } else {
                        sellOneLine(seller, item, quantity);
                    }
                }),
                () -> assertSaleState(seller, 1, 0, 0),
                () -> assertSaleState(savedCashier(), 1, 0, 0),
                () -> assertTrue(receipts().isEmpty(), "unexpected receipt")
        );
    }

    @Test
    void aQuantitySumAboveTheStockRangeIsRejected() throws Exception {
        Item item = new Item("Keyboard", 60, 100, null, Integer.MAX_VALUE);
        Cashier seller = cashier("C01", item);

        assertThrows(IllegalArgumentException.class, () -> seller.createBill(
                new ArrayList<>(List.of(item, item)), new ArrayList<>(List.of(Integer.MAX_VALUE, 1))));
        assertSaleState(seller, Integer.MAX_VALUE, 0, 0);
        assertSaleState(savedCashier(), Integer.MAX_VALUE, 0, 0);
        assertTrue(receipts().isEmpty());
    }

    @Test
    void aShortageOnTheSecondProductDoesNotDeductTheFirst() throws Exception {
        Item keyboard = new Item("Keyboard", 60, 100, null, 3);
        Item cable = new Item("Cable", 5, 12, null, 0);
        Cashier seller = cashier("C01", keyboard, cable);

        assertThrows(IllegalArgumentException.class, () -> seller.createBill(
                new ArrayList<>(List.of(keyboard, cable)), new ArrayList<>(List.of(1, 1))));
        Cashier saved = savedCashier();
        assertAll(
                () -> assertSaleState(seller, 3, 0, 0),
                () -> assertEquals(0, cable.getQuantity()),
                () -> assertSaleState(saved, 3, 0, 0),
                () -> assertEquals(0, saved.getItem().get(1).getQuantity()),
                () -> assertTrue(receipts().isEmpty())
        );
    }

    @ParameterizedTest
    @EnumSource(InvalidInput.class)
    void malformedInputIsRejectedBeforeRecordingAnything(InvalidInput input) throws Exception {
        Item item = new Item("Keyboard", 60, 100, null, 2);
        Cashier seller = cashier("C01", item);
        var items = new ArrayList<>(List.of(item));
        var quantities = new ArrayList<>(List.of(1));
        assertThrows(IllegalArgumentException.class, () -> {
            switch (input) {
                case NULL_ITEMS -> seller.createBill(null, quantities);
                case NULL_QUANTITIES -> seller.createBill(items, null);
                case MISSING_QUANTITY -> seller.createBill(items, new ArrayList<>());
                case EMPTY_CART -> seller.createBill(new ArrayList<>(), new ArrayList<>());
                case NULL_SINGLE_ITEM -> seller.createBillOneItem(null, 1);
            }
        });
        assertSaleState(seller, 2, 0, 0);
        assertSaleState(savedCashier(), 2, 0, 0);
        assertTrue(receipts().isEmpty());
    }

    private static Bill sellOneLine(Cashier seller, Item item, int quantity) {
        return seller.createBill(new ArrayList<>(List.of(item)), new ArrayList<>(List.of(quantity)));
    }

    private static void assertSaleState(Cashier seller, int stock, int bills, double revenue) {
        Item item = seller.getItem().get(0);
        assertAll(
                () -> assertEquals(stock, item.getQuantity(), "units in stock"),
                () -> assertEquals(stock == 0, item.getIsItemOutOfStock(), "availability"),
                () -> assertEquals(bills, seller.getBillsCount(), "bill history"),
                () -> assertEquals(revenue, seller.getTotalAmountForDay(), 0.0001, "daily revenue"),
                () -> assertEquals(revenue, seller.getTotalAmountWon(), 0.0001, "lifetime revenue")
        );
    }
}
