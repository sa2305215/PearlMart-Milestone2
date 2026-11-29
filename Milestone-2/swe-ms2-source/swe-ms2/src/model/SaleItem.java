package model;

import java.math.BigDecimal;

public class SaleItem {
	private InventoryItem item;
	private int quantity;
	private BigDecimal unitPrice;

	// creates a sale line for an item and quantity at the given unit price (the price at the time of the sale)
	public SaleItem(InventoryItem item, int quantity, BigDecimal unitPrice) {
		this.item = item;
		this.quantity = quantity;
		this.unitPrice = unitPrice;
	}

	// unit price x quantity
	public BigDecimal calculateSubtotal() {
		return unitPrice.multiply(BigDecimal.valueOf(quantity));
	}

	// adds to the line's quantity when the same item is entered again
	public void addQuantity(int qty) {
		quantity += qty;
	}

	public InventoryItem getItem() {
		return item;
	}

	public int getQuantity() {
		return quantity;
	}

	public BigDecimal getUnitPrice() {
		return unitPrice;
	}
}
