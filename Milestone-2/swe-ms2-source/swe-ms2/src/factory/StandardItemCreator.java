package factory;

import model.InventoryItem;
import model.ItemDetails;

public class StandardItemCreator extends InventoryItemCreator {

	public InventoryItem createItem(ItemDetails itemDetails, int initialQuantity) {
		System.out.println("Factory name: " + itemDetails.getName());
		
		return new InventoryItem(new ItemDetails(itemDetails.getItemId(),itemDetails.getBarcode(),itemDetails.getName(),
				itemDetails.getPrice(), itemDetails.getManufacturer(), itemDetails.getPlaceOfOrigin(),
				itemDetails.getExpirationDate(), itemDetails.getComments()), 
				initialQuantity);
				
	}
}
