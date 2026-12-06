package model;

import support.StoreFixture;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BillTest extends StoreFixture {
    private Bill bill;

    @BeforeEach
    void createBill() {
        Item keyboard = new Item("Keyboard", 60, 100, null, 10);
        Cashier cashier = cashier("C01", keyboard);
        bill = new Bill(new ArrayList<>(List.of(keyboard)),
                new ArrayList<>(List.of(2)), cashier);
    }

    @Test
    void totalUsesSellingPriceTimesQuantity() {
        assertEquals(200.0, bill.getTotalAmountOfBill(), 0.001);
    }

    @ParameterizedTest
    @CsvSource({"0, 200", "25, 150", "100, 0"})
    void appliesValidDiscount(double rate, double expected) {
        assertEquals(expected, bill.applyDiscount(rate), 0.001);
    }

    @ParameterizedTest
    @ValueSource(doubles = {-1, 101})
    void rejectsDiscountOutsideAllowedRange(double rate) {
        assertThrows(IllegalArgumentException.class, () -> bill.applyDiscount(rate));
    }

    @Test
    void addingAnotherLineIncludesItsPriceAndQuantity() {
        Item cable = new Item("Cable", 4, 12.50, null, 3);
        bill.addItem(cable, 3);
        assertEquals(237.50, bill.getTotalAmountOfBill(), 0.001);
    }
}
