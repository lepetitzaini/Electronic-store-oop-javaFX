package model;

import org.junit.jupiter.api.Test;
import support.StoreFixture;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class StoreOperationsIT extends StoreFixture {
    @Test
    void changingOneCashierPreservesTheOtherStoredRecord() throws Exception {
        Cashier first = cashier("C01");
        cashier("C02");
        first.setPermission(false);

        Map<String, Boolean> permissions = records("cashiers.dat", Cashier.class).stream()
                .collect(Collectors.toMap(Cashier::getCashierId, Cashier::hasPermissionToWork));
        assertEquals(Map.of("C01", false, "C02", true), permissions);
    }

    @Test
    void administratorCanRevokeAndRestoreACashiersWorkPermission() throws Exception {
        Cashier employee = cashier("C01");
        Administrator admin = new Administrator("Test", "Admin", LocalDate.of(1990, 1, 1),
                1, "Test address", "A01", "test", "A01-employee", "Administrator", 100,
                new ArrayList<>(), new ArrayList<>(List.of(employee)), new ArrayList<>());
        admin.revokePermission(employee.getEmployeeId());
        assertFalse(employee.hasPermissionToWork());
        assertFalse(savedCashier().hasPermissionToWork());
        admin.givePermission(employee.getEmployeeId());
        assertTrue(employee.hasPermissionToWork());
        assertTrue(savedCashier().hasPermissionToWork());
    }

    @Test
    void removingACashierByIdKeepsTheOtherEmployeeInTheSavedRoster() throws Exception {
        Cashier first = cashier("C01");
        Cashier second = cashier("C02");
        Administrator admin = new Administrator("Test", "Admin", LocalDate.of(1990, 1, 1),
                1, "Test address", "A01", "test", "A01-employee", "Administrator", 100,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        admin.addCashier(first);
        admin.addCashier(second);
        admin.removeCashier(first.getCashierId());

        assertEquals(List.of(second), admin.getCashiers());
        var saved = records("administrators.dat", Administrator.class);
        assertEquals(1, saved.size());
        assertEquals(List.of("C02"), saved.get(0).getCashiers().stream().map(Cashier::getCashierId).toList());
    }

    @Test
    void replenishingASectorRestocksOnlyProductsBelowTheThreshold() {
        Supplier supplier = new Supplier(true, "Fixture supplier");
        Item low = new Item("Cable", 3, 8, supplier, 4);
        Item sufficient = new Item("Adapter", 5, 10, supplier, 5);
        var items = new ArrayList<>(List.of(low, sufficient));
        var suppliers = new ArrayList<>(List.of(supplier));
        Sector sector = new Sector(items, "Accessories", new int[]{4, 5}, suppliers);
        Manager manager = new Manager("Test", "Manager", LocalDate.of(1990, 1, 1), 1,
                "Test address", "M01-employee", "M01", "test", "Manager", 100,
                new ArrayList<>(List.of(sector)), new ArrayList<>(), suppliers, items);

        manager.notifySupplierToIncreaseStock(3);
        assertEquals(7, low.getQuantity());
        assertEquals(5, sufficient.getQuantity());
    }
}
