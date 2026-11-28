package pearlmart;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

final class Inventory {
    record Item(String id, String barcode, String name, BigDecimal price, String manufacturer,
                String origin, LocalDate expiration, String comments, int quantity) {
        Item withQuantity(int value) {
            return new Item(id, barcode, name, price, manufacturer, origin, expiration, comments, value);
        }
    }

    record Movement(String itemId, int change, UUID saleId) {}
    private final Map<String, Item> items = new LinkedHashMap<>();
    private final List<Movement> movements = new ArrayList<>();
    private final ItemCreator creator = new StandardItemCreator();

    // Factory Method: registration uses the same validation for every concrete creator.
    abstract static class ItemCreator {
        final Item create(Item item) {
            positive(item.quantity());
            for (String field : List.of(item.id(), item.barcode(), item.name(), item.manufacturer(), item.origin())) {
                if (field.isBlank()) throw new IllegalArgumentException("Complete all required item fields.");
            }
            BigDecimal price = item.price();
            if (price.signum() < 0 || price.stripTrailingZeros().scale() > 2)
                throw new IllegalArgumentException("Enter a nonnegative price with at most two decimal places.");
            return build(item);
        }

        protected abstract Item build(Item item);
    }

    static final class StandardItemCreator extends ItemCreator {
        @Override protected Item build(Item item) {
            return new Item(item.id().strip(), item.barcode().strip(), item.name().strip(), item.price().setScale(2),
                item.manufacturer().strip(), item.origin().strip(), item.expiration(), item.comments(), item.quantity());
        }
    }

    Item register(Item draft) {
        Item item = creator.create(draft);
        if (find(item.id()).isPresent() || find(item.barcode()).isPresent())
            throw new IllegalArgumentException("That identifier or barcode is already registered.");
        items.put(item.id(), item);
        movements.add(new Movement(item.id(), item.quantity(), null));
        return item;
    }

    Item restock(String key, int quantity) {
        positive(quantity);
        Item item = require(key);
        if (quantity > Integer.MAX_VALUE - item.quantity())
            throw new IllegalArgumentException("The resulting stock exceeds the supported quantity.");
        Item updated = item.withQuantity(item.quantity() + quantity);
        items.put(item.id(), updated);
        movements.add(new Movement(item.id(), quantity, null));
        return updated;
    }

    Optional<Item> find(String key) {
        String normalized = key.strip();
        return items.values().stream().filter(item -> item.id().equals(normalized) || item.barcode().equals(normalized)).findFirst();
    }

    Item require(String key) {
        return find(key).orElseThrow(() -> new IllegalArgumentException("Unknown item: " + key));
    }

    void deduct(Map<String, Integer> quantities, UUID saleId) {
        Map<String, Item> updates = new LinkedHashMap<>();
        List<Movement> saleMovements = new ArrayList<>();
        quantities.forEach((id, quantity) -> {
            Item item = require(id);
            available(item, quantity);
            updates.put(id, item.withQuantity(item.quantity() - quantity));
            saleMovements.add(new Movement(id, -quantity, saleId));
        });
        items.putAll(updates);
        movements.addAll(saleMovements);
    }

    static void available(Item item, int quantity) {
        positive(quantity);
        if (quantity > item.quantity())
            throw new IllegalArgumentException(item.name() + " has only " + item.quantity() + " available.");
    }

    static void positive(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
    }

    List<Item> items() { return List.copyOf(items.values()); }
    List<Movement> movements() { return List.copyOf(movements); }
}
