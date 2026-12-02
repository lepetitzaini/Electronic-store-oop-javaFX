package model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BillTest {
    private Bill bill;

    @BeforeEach
    void createBill() throws IOException {
        Files.createDirectories(Path.of("src/dao"));
        Item keyboard = new Item("Keyboard", 60, 100, null, 10);
        Cashier cashier = new Cashier("Test", "Cashier", LocalDate.of(2000, 1, 1),
                1, "Test address", "C01", "test", "E01", "cashier", 0);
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
}
