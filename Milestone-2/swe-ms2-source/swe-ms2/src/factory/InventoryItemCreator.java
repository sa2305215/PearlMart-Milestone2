package factory;

import model.InventoryItem;
import model.ItemDetails;

public abstract class InventoryItemCreator {

	public abstract InventoryItem createItem(ItemDetails itemDetails, int initialQuantity);
}
