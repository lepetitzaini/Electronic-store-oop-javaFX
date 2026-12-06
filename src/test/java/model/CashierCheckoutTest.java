package model;

import org.junit.jupiter.api.Test;
import support.StoreFixture;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CashierCheckoutTest extends StoreFixture {
    @Test
    void billsOnlyTheSelectedProductWhenNamesMatch() {
        Item basic = new Item("Cable - USB", 5, 10, null, 3);
        Item braided = new Item("Cable - USB", 12, 25, null, 3);
        Cashier seller = cashier("C01", basic, braided);

        Bill bill = seller.checkout(List.of(braided, braided));

        assertEquals(50, bill.getTotalAmountOfBill(), 0.001);
        assertEquals(3, basic.getQuantity());
        assertEquals(1, braided.getQuantity());
    }
}
