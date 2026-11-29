package pearlmart;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WorkflowTest {
    private Inventory inventory;
    private SalesFacade sales;

    @BeforeEach void setUp() {
        inventory = new Inventory();
        sales = new SalesFacade(inventory, new SalesFacade.PricingRules(
            new BigDecimal("0.05"), new BigDecimal("100"), BigDecimal.ZERO));
    }

    private static Inventory.Item item(String id, String barcode, int quantity) {
        return new Inventory.Item(id, barcode, "Rice", new BigDecimal("50.00"),
            "Pearl Foods", "Qatar", null, "", quantity);
    }

    @Test void registersNewItemAndMovement() {
        inventory.register(item("R", "101", 4));
        assertEquals(4, inventory.require("101").quantity());
        assertEquals(1, inventory.movements().size());
        assertEquals(4, inventory.movements().getFirst().change());
    }

    @Test void restocksExistingItemByBarcode() {
        inventory.register(item("R", "101", 4));
        assertEquals(7, inventory.restock("101", 3).quantity());
        assertEquals(7, inventory.require("R").quantity());
        assertEquals(new Inventory.Movement("R", 3, null), inventory.movements().getLast());
    }

    @Test void rejectsDuplicateAndNonpositiveWithoutChangingStock() {
        inventory.register(item("R", "101", 4));
        assertThrows(IllegalArgumentException.class, () -> inventory.register(item("S", "101", 2)));
        assertThrows(IllegalArgumentException.class, () -> inventory.restock("R", 0));
        assertEquals(4, inventory.require("R").quantity());
        assertEquals(1, inventory.movements().size());
        assertEquals(1, inventory.items().size());
    }

    @Test void confirmsMultilineSaleOnceWithReceiptAndDiscount() {
        inventory.register(item("R", "101", 1));
        inventory.register(item("S", "102", 4));
        inventory.restock("R", 3);
        sales.start();
        sales.setLine("101", 2);
        sales.setLine("S", 1);
        assertEquals(new BigDecimal("142.50"), sales.quote().payable());
        assertEquals(4, inventory.require("R").quantity());
        SalesFacade.SalesReceipt receipt = sales.confirm();
        assertEquals(2, receipt.lines().size());
        assertEquals(new BigDecimal("7.50"), receipt.totals().discount());
        assertThrows(IllegalArgumentException.class, sales::confirm);
        assertEquals(2, inventory.require("R").quantity());
        assertEquals(3, inventory.require("S").quantity());
        assertEquals(1, sales.receipts().size());
        assertEquals(2, inventory.movements().stream().filter(m -> receipt.id().equals(m.saleId())).count());
    }

    @Test void rejectsUnknownAndInsufficientLines() {
        inventory.register(item("R", "101", 4));
        sales.start();
        assertThrows(IllegalArgumentException.class, () -> sales.setLine("missing", 1));
        assertThrows(IllegalArgumentException.class, () -> sales.setLine("R", 5));
        assertThrows(IllegalArgumentException.class, sales::confirm);
        assertEquals(4, inventory.require("R").quantity());
        assertEquals(1, inventory.movements().size());
    }

    @Test void cancellationRecordsPendingLinesWithoutDeduction() {
        inventory.register(item("R", "101", 4));
        sales.start();
        sales.setLine("R", 2);
        SalesFacade.Cancellation cancellation = sales.cancel();
        assertEquals(2, cancellation.lines().getFirst().quantity());
        assertEquals(1, sales.cancellations().size());
        assertEquals(4, inventory.require("R").quantity());
        assertEquals(1, inventory.movements().size());
        assertTrue(sales.receipts().isEmpty());
        assertThrows(IllegalArgumentException.class, sales::confirm);
    }

    @Test void failedFinalStockCheckDoesNotDeductOtherLines() {
        inventory.register(item("R", "101", 4));
        inventory.register(item("S", "102", 4));
        sales.start();
        sales.setLine("R", 2);
        sales.setLine("S", 2);
        inventory.deduct(Map.of("S", 3), java.util.UUID.randomUUID());
        assertThrows(IllegalArgumentException.class, sales::confirm);
        assertEquals(4, inventory.require("R").quantity());
        assertEquals(1, inventory.require("S").quantity());
        assertEquals(3, inventory.movements().size());
        assertTrue(sales.receipts().isEmpty());
    }
}
