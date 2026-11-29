package service;

import factory.InventoryItemCreator;
import model.InventoryMovement.MovementType;
import model.InventoryItem;
import model.InventoryMovement;
import model.ItemDetails;
import repository.InventoryItemContainer;
import repository.InventoryMovementContainer;

public class InventoryService {

	private InventoryItemContainer itemContainer;
	private InventoryMovementContainer movementContainer;
	private InventoryItemCreator itemCreator;
	//before applying changes - pending status
	private ItemDetails pendingDetails;
	private int pendingQuantity;
	private String pendingItemId;
	private int pendingOldQuantity;
	private boolean pendingIsNew;
	private boolean hasPendingAddition;
	public InventoryService(InventoryItemContainer itemContainer, InventoryMovementContainer movementContainer,
			InventoryItemCreator itemCreator) {
		this.itemContainer = itemContainer;
		this.movementContainer = movementContainer;
		this.itemCreator = itemCreator;
		
	}
	
	//item search using barcode or id
	
	public InventoryItem findByCode(String code) {
		
		if (code.trim().isEmpty()||code==null) {
			throw new IllegalArgumentException("Item id/barcode field is empty.");
			
		}
		return itemContainer.findByCode(code.trim());
	}
	
	//item validation
	
	private void validateAddition(ItemDetails itemDetails, int quantity) {
		
		if (itemDetails==null) {
			throw new IllegalArgumentException("Item details are required.");
			
		}
		
		if(itemDetails.getItemId().trim().isEmpty()||itemDetails.getItemId()==null) {
			throw new IllegalArgumentException("Item id is required.");
		}
		
		if (quantity <=0) {
			throw new IllegalArgumentException("Inavlid value. Item quantity must be positive.");
			
		}
		

	}
	
	//item validation when registering a new item
	
	private void validateNewItem(ItemDetails itemDetails) {
		if(itemDetails.getBarcode()==null||itemDetails.getName()==null||
				itemDetails.getManufacturer()==null||itemDetails.getPlaceOfOrigin()==null||
				itemDetails.getBarcode().trim().isEmpty()||itemDetails.getName().trim().isEmpty()||
				itemDetails.getManufacturer().trim().isEmpty()||itemDetails.getPlaceOfOrigin().trim().isEmpty()) {
			throw new IllegalArgumentException("Item fields incomplete.");
		}
		
		if (itemDetails.getPrice()==null||itemDetails.getPrice().signum()<0) {
			throw new IllegalArgumentException("Price must not be less than zero.");
		}
	}
	
	public int previewAddition(ItemDetails itemDetails, int quantity) {
		hasPendingAddition=false; //yet to validate 
		validateAddition(itemDetails,quantity);
		InventoryItem existingItem = itemContainer.findByCode(itemDetails.getItemId());
		int potentialQuantity;
		
		//evaluating item returned
		
		//case 1 - item does not exist 
		if (existingItem==null) {
			validateNewItem(itemDetails);
			pendingOldQuantity=0;
			pendingIsNew=true;
			potentialQuantity=quantity;
		}
		//case 2 - item exists ; record increased quantity and old quantity
		else {
			
			potentialQuantity = existingItem.getAvailableQuantity()+quantity;
			pendingOldQuantity = existingItem.getAvailableQuantity();
			pendingIsNew=false;
		}
		
		pendingDetails = itemDetails;
		pendingQuantity = quantity;

		// Save the ID of the item being added or updated
		pendingItemId = itemDetails.getItemId();

		hasPendingAddition = true;
		
		//returns the potential quantity (existing quantity + quantity to be added)
		return potentialQuantity;
		
	}
	
	public InventoryItem commitAddition() {
		
		if (!hasPendingAddition) {
			throw new IllegalStateException("Cannot commit addition without previewing.");
			
		}
		
		hasPendingAddition=false;
		InventoryItem item;
		
		//in the case where a new item is being added
		if (pendingIsNew) { 
			
			//validating item ID for new item
			if (itemContainer.findByCode(pendingItemId)!=null||itemContainer.findByCode(pendingDetails.getBarcode())!=null) {
				throw new IllegalStateException("Item id or barcode already exists in the system");
			}
		
			item = itemCreator.createItem(pendingDetails, pendingQuantity);
		}
		else {
			item = itemContainer.findByCode(pendingItemId);
			//validating the existing item
			if (item==null||item.getAvailableQuantity()!=pendingOldQuantity) {
				throw new IllegalStateException();
			}
		}
		
		int movementId = movementContainer.generateMovementId();
		InventoryMovement movement = new InventoryMovement (movementId, item.getItemId(),pendingQuantity, MovementType.ADDITION);
		if (pendingIsNew) {
			itemContainer.add(item);
		
			try {
				movementContainer.add(movement);
			}
			catch (Exception exception) {
				//roll back on addition if recording a movement fails
				itemContainer.remove(item);
				throw new IllegalStateException("Failure in adding item.");
				} 
		}
		else {
			
			movementContainer.add(movement);
			try {
				item.updateItemWithAddedQuantity(pendingQuantity);
			}
			catch(Exception exception) {
				//roll back on storing movement if item update fails
				movementContainer.remove(movement);
				throw new IllegalStateException("Failure in adding item.");
			}
		}
		return item;
		
	}
}
		