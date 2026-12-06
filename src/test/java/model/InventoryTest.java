package model;

import org.junit.jupiter.api.Test;
import support.StoreFixture;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryTest extends StoreFixture {
    @Test
    void addingAProductIncreasesTheNumberOfCatalogEntries() {
        Item keyboard = new Item("Keyboard", 60, 100, null, 8);
        Item mouse = new Item("Mouse", 10, 25, null, 4);
        Inventory inventory = new Inventory(new ArrayList<>(List.of(keyboard)));
        inventory.addNewItem(mouse);
        assertEquals(List.of(keyboard, mouse), inventory.getItems());
        assertEquals(2, inventory.getNrofItems());
    }

    @Test
    void addingANullItemLeavesAnEmptyInventoryEmpty() {
        Inventory inventory = new Inventory(new ArrayList<>());
        inventory.addNewItem(null);
        assertTrue(inventory.getItems().isEmpty());
        assertEquals(0, inventory.getNrofItems());
    }
}
