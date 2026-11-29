package model;

import java.time.LocalDateTime;

public class InventoryMovement {
	public enum MovementType { ADDITION, SALE }

	private int movementId;
	private String itemId;
	private int quantity;
	private MovementType movementType;
	private LocalDateTime movementDate;

	// records one stock change (an addition or a sale) with its time; the quantity must be positive
	public InventoryMovement(int movementId, String itemId, int quantity, MovementType movementType) {
		if (quantity <= 0) {
			throw new IllegalArgumentException("Invalid value. Quantity must be a positive value.");
		}
		this.movementId = movementId;
		this.itemId = itemId;
		this.quantity = quantity;
		this.movementType = movementType;
		this.movementDate = LocalDateTime.now();
	}

	public int getMovementId() {
		return movementId;
	}

	public String getItemId() {
		return itemId;
	}

	public int getQuantity() {
		return quantity;
	}

	public MovementType getMovementType() {
		return movementType;
	}

	public LocalDateTime getMovementDate() {
		return movementDate;
	}
}