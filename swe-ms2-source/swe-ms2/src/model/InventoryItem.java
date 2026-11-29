package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class InventoryItem {
	private String itemId;
	private String barcode;
	private String name;
	private int availableQuantity;
	private BigDecimal price;
	private String manufacturer;
	private String placeOfOrigin;
	private LocalDate expirationDate;
	private String comments;



	public InventoryItem(ItemDetails itemDetails, int quantity) {

	    this.itemId = itemDetails.getItemId();
	    this.barcode = itemDetails.getBarcode();
	    this.name = itemDetails.getName();
	    this.price = itemDetails.getPrice();
	    this.manufacturer = itemDetails.getManufacturer();
	    this.placeOfOrigin = itemDetails.getPlaceOfOrigin();
	    this.expirationDate = itemDetails.getExpirationDate();
	    this.comments = itemDetails.getComments();
	    this.availableQuantity = quantity;
	}
	public String getItemId() {
		return itemId;
	}

	public String getBarcode() {
		return barcode;
	}

	public String getName() {
		return name;
	}

	public int getAvailableQuantity() {
		return availableQuantity;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public String getManufacturer() {
		return manufacturer;
	}

	public String getPlaceOfOrigin() {
		return placeOfOrigin;
	}

	public LocalDate getExpirationDate() {
		return expirationDate;
	}

	public String getComments() {
		return comments;
	}
	
	public void updateItemWithAddedQuantity(int quantity) {
		if (quantity <= 0) {
			throw new IllegalArgumentException("Invalid value. Quantity must be a positive value.");
			
		}
		else
			availableQuantity += quantity;
	}

	// throws if the quantity isn't positive or is more than the stock; the message gives the available quantity
	public void verifyAvailability(int quantity) {
		if (quantity <= 0) {
			throw new IllegalArgumentException("Invalid value. Quantity must be a positive value.");
		}
		if (quantity > availableQuantity) {
			throw new IllegalArgumentException("Insufficient stock for " + name + ". Available quantity: " + availableQuantity);
		}
	}

	// takes units out of the stock after checking that they are available
	public void decrementQuantity(int quantity) {
		verifyAvailability(quantity);
		availableQuantity -= quantity;
	}

	// returns true if a text field is null or blank
	private boolean isMissing(String value) {
		return value == null || value.isBlank();
	}
}


	

