package repository;

import java.util.ArrayList;

import model.InventoryItem;
import model.SaleItem;

public class InventoryItemContainer {

	private ArrayList<InventoryItem> items;
	
	public InventoryItemContainer() {
		items = new ArrayList<>();
	}
	
	public InventoryItem findByCode(String code) {
		if (code==null || code.trim().isEmpty()) {
			return null;
		}
		
		for (InventoryItem item : items) {
			if (item.getBarcode().equals(code)||item.getItemId().equals(code)) {
				return item;
			}
		}
		return null;
	}
	
	public boolean checkUniqueKeys(InventoryItem newItem) {
		for (InventoryItem item:items) {
			if (item.getItemId().equals(newItem.getItemId())||
				item.getBarcode().equals(newItem.getBarcode())) {
				return false;
			}}
			return true;
	}
	
	
	
	public void add(InventoryItem newItem) {
		if (!checkUniqueKeys(newItem)) {
			throw new IllegalArgumentException("Item barcode/id already exists in the system.");
		}
			items.add(newItem);
			
			
		}
		// checks again that each line's item is still in the inventory with enough stock; throws if not
		public void recheckStock(ArrayList<SaleItem> lines) {
			for (SaleItem line : lines) {
				InventoryItem item = findByCode(line.getItem().getItemId());
				if (item == null) {
					throw new IllegalArgumentException("Item " + line.getItem().getItemId() + " is no longer in the inventory.");
				}
				item.verifyAvailability(line.getQuantity());
			}
		
	}
	
	public void remove(InventoryItem item) {
		items.remove(item);
	}

	public ArrayList<InventoryItem> getItems() {
		return items;
	}
}
