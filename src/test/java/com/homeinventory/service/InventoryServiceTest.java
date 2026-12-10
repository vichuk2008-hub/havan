package com.homeinventory.service;

import com.homeinventory.model.InventoryItem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InventoryServiceTest {
    @Test
    void parsesInventoryFormAndOptionalFields() {
        InventoryItem item = InventoryService.fromForm(7, "", "3", "Coffee maker", "2", "49.95",
                "2026-02-01", "", "2028-02-01", "Acme", "Kitchen", "", "https://example.com/item.jpg");

        assertEquals(7, item.getUserId());
        assertEquals(3, item.getCategoryId());
        assertEquals("Coffee maker", item.getName());
        assertEquals(2, item.getQuantity());
        assertEquals("49.95", item.getPurchasePrice().toPlainString());
        assertNull(item.getExpiryDate());
        assertNull(item.getDescription());
    }

    @Test
    void rejectsMalformedNumericAndDateFields() {
        assertThrows(IllegalArgumentException.class, () -> InventoryService.fromForm(1, "", "a", "Item", "1",
                "4.00", "", "", "", "", "", "", ""));
        assertThrows(IllegalArgumentException.class, () -> InventoryService.fromForm(1, "", "1", "Item", "1",
                "4.00", "not-a-date", "", "", "", "", "", ""));
    }

    @Test
    void rejectsDescriptionsLongerThanTheFormLimitBeforeDatabaseAccess() {
        InventoryItem item = InventoryService.fromForm(1, "", "1", "Item", "1",
                "4.00", "", "", "", "", "", "x".repeat(2001), "");

        assertThrows(IllegalArgumentException.class, () -> new InventoryService().create(1, item));
    }
}
