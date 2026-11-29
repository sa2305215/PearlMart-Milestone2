package pearlmart;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

final class SalesFacade {
    record Line(String itemId, String name, BigDecimal price, int quantity) {
        BigDecimal amount() { return price.multiply(BigDecimal.valueOf(quantity)); }
    }

    record Totals(BigDecimal subtotal, BigDecimal discount, BigDecimal tax, BigDecimal payable) {}
    record SalesReceipt(UUID id, List<Line> lines, Totals totals) {}
    record Cancellation(UUID id, List<Line> lines) {}

    record PricingRules(BigDecimal discountRate, BigDecimal discountThreshold, BigDecimal taxRate) {
        PricingRules {
            if (discountRate.signum() < 0 || discountRate.compareTo(BigDecimal.ONE) > 0
                || taxRate.signum() < 0 || taxRate.compareTo(BigDecimal.ONE) > 0 || discountThreshold.signum() < 0)
                throw new IllegalArgumentException("Invalid discount or tax policy.");
        }

        Totals apply(BigDecimal subtotal) {
            BigDecimal discount = subtotal.compareTo(discountThreshold) >= 0
                ? subtotal.multiply(discountRate).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2);
            BigDecimal net = subtotal.subtract(discount);
            BigDecimal tax = net.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
            return new Totals(subtotal, discount, tax, net.add(tax));
        }
    }

    private final Inventory inventory;
    private final PricingRules rules;
    private final Map<String, Line> pending = new LinkedHashMap<>();
    private final List<SalesReceipt> receipts = new ArrayList<>();
    private final List<Cancellation> cancellations = new ArrayList<>();
    private UUID saleId;

    SalesFacade(Inventory inventory, PricingRules rules) {
        this.inventory = Objects.requireNonNull(inventory);
        this.rules = Objects.requireNonNull(rules);
    }

    void start() {
        if (saleId != null) throw new IllegalArgumentException("Finish or cancel the pending sale first.");
        saleId = UUID.randomUUID();
    }

    void setLine(String key, int quantity) {
        requirePending();
        Inventory.Item item = inventory.require(key);
        Inventory.available(item, quantity);
        Line previous = pending.get(item.id());
        BigDecimal price = previous == null ? item.price() : previous.price();
        pending.put(item.id(), new Line(item.id(), item.name(), price, quantity));
    }

    void removeLine(String itemId) {
        requirePending();
        pending.remove(itemId);
    }

    Totals quote() {
        requirePending();
        if (pending.isEmpty()) throw new IllegalArgumentException("Add at least one item to calculate the sale.");
        return rules.apply(pending.values().stream().map(Line::amount).reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    SalesReceipt confirm() {
        Totals totals = quote();
        SalesReceipt receipt = new SalesReceipt(saleId, lines(), totals);
        Map<String, Integer> quantities = new LinkedHashMap<>();
        pending.values().forEach(line -> quantities.put(line.itemId(), line.quantity()));
        inventory.deduct(quantities, saleId);
        receipts.add(receipt);
        finish();
        return receipt;
    }

    Cancellation cancel() {
        requirePending();
        Cancellation cancellation = new Cancellation(saleId, lines());
        cancellations.add(cancellation);
        finish();
        return cancellation;
    }

    List<Line> lines() { return List.copyOf(pending.values()); }
    List<SalesReceipt> receipts() { return List.copyOf(receipts); }
    List<Cancellation> cancellations() { return List.copyOf(cancellations); }

    private void requirePending() {
        if (saleId == null) throw new IllegalArgumentException("Start a new sale first.");
    }

    private void finish() {
        pending.clear();
        saleId = null;
    }
}
