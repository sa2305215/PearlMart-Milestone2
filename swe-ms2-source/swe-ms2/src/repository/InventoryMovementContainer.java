
package repository;

import java.util.ArrayList;
import model.InventoryMovement;

public class InventoryMovementContainer {

    private ArrayList<InventoryMovement> movements;
    private int nextMovementId;

    public InventoryMovementContainer() {
        movements = new ArrayList<>();
        nextMovementId = 1;
    }

    // Generate a unique ID for each movement
    public int generateMovementId() {
        return nextMovementId++;
    }

    // Add one inventory movement (UC04 and UC13)
    public void add(InventoryMovement movement) {

        if (movement == null) {
            throw new IllegalArgumentException(
                "Movement cannot be null");
        }

        if (findById(movement.getMovementId()) != null) {
            throw new IllegalArgumentException(
                "Movement ID already exists in the system");
        }

        movements.add(movement);
    }

    // Add multiple movements for a completed sale (UC13)
    public void addAll(ArrayList<InventoryMovement> saleMovements) {

        if (saleMovements == null) {
            throw new IllegalArgumentException(
                "Movement list cannot be null");
        }

        // Check all movement IDs before adding anything
        ArrayList<Integer> ids = new ArrayList<>();

        for (InventoryMovement movement : saleMovements) {

            if (movement == null) {
                throw new IllegalArgumentException(
                    "Movement cannot be null");
            }

            int id = movement.getMovementId();

            if (findById(id) != null || ids.contains(id)) {
                throw new IllegalArgumentException(
                    "Duplicate movement ID");
            }

            ids.add(id);
        }

        // All IDs are valid, so add the movements
        movements.addAll(saleMovements);
    }

    // Find a movement using its ID
    public InventoryMovement findById(int movementId) {

        for (InventoryMovement movement : movements) {
            if (movement.getMovementId() == movementId) {
                return movement;
            }
        }

        return null;
    }

    // Remove one movement (used if a transaction fails)
    public void remove(InventoryMovement movement) {
        movements.remove(movement);
    }

    // Remove multiple movements (UC13 rollback)
    public void removeAll(ArrayList<InventoryMovement> saleMovements) {
        movements.removeAll(saleMovements);
    }

    // Return a copy of the movement list
    public ArrayList<InventoryMovement> getMovements() {
        return new ArrayList<>(movements);
    }
}
