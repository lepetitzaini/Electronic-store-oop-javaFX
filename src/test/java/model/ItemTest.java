package model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import support.StoreFixture;

import static org.junit.jupiter.api.Assertions.*;

class ItemTest extends StoreFixture {
    private Item keyboard() {
        return new Item("Keyboard", 60, 100, null, 2);
    }

    @Test
    void sellingTheLastUnitsThenRestockingUpdatesAvailability() {
        Item item = keyboard();
        item.decreaseStock(2);
        assertAll(() -> assertEquals(0, item.getQuantity()),
                () -> assertTrue(item.getIsItemOutOfStock()));
        item.increaseStock(3);
        assertAll(() -> assertEquals(3, item.getQuantity()),
                () -> assertFalse(item.getIsItemOutOfStock()));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 3})
    void rejectsInvalidDeductionsWithoutChangingStock(int quantity) {
        Item item = keyboard();
        assertThrows(IllegalArgumentException.class, () -> item.decreaseStock(quantity));
        assertEquals(2, item.getQuantity());
        assertFalse(item.getIsItemOutOfStock());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void rejectsNonpositiveRestocks(int quantity) {
        Item item = keyboard();
        assertThrows(IllegalArgumentException.class, () -> item.increaseStock(quantity));
        assertEquals(2, item.getQuantity());
    }

    @ParameterizedTest
    @CsvSource({"0, 100", "12.5, 87.5", "100, 0"})
    void discountChangesTheSellingPriceAndPreservesCost(double rate, double expected) {
        Item item = keyboard();
        item.applyDiscount(rate);
        assertEquals(expected, item.getSellingPrice(), 0.0001);
        assertEquals(60, item.getPurchasePrice(), 0.0001);
    }

    @ParameterizedTest
    @ValueSource(doubles = {-0.01, 100.01})
    void rejectsOutOfRangeDiscountsWithoutChangingPrice(double rate) {
        Item item = keyboard();
        assertThrows(IllegalArgumentException.class, () -> item.applyDiscount(rate));
        assertEquals(100, item.getSellingPrice(), 0.0001);
    }
}
