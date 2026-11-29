package service;

import model.InventoryItem;
import model.SaleItem;
import repository.InventoryItemContainer;

public class VerifyAvailabilityService {
	private InventoryItemContainer inventoryItemContainer;

	// creates the service with the shared InventoryItemContainer, where items are looked up
	public VerifyAvailabilityService(InventoryItemContainer inventoryItemContainer) {
		this.inventoryItemContainer = inventoryItemContainer;
	}

	// UC14: finds the item by ID or barcode and checks the quantity is positive and in stock; returns a sale
	// line at the current price, or throws if the code is missing or unknown or the quantity isn't available
	public SaleItem verifyAvailability(String code, int qty) {
		if (code == null || code.isBlank()) {
			throw new IllegalArgumentException("Missing information. Enter an item ID or barcode.");
		}

		InventoryItem item = inventoryItemContainer.findByCode(code);
		if (item == null) {
			throw new IllegalArgumentException("Item " + code + " was not found.");
		}

		item.verifyAvailability(qty);

		return new SaleItem(item, qty, item.getPrice());
	}
}
