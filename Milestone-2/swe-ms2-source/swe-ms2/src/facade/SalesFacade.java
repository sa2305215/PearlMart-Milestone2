package facade;

import java.math.BigDecimal;
import java.util.ArrayList;

import model.InventoryItem;
import model.Sale;
import model.SaleItem;
import model.SalesReceipt;
import repository.InventoryItemContainer;
import repository.InventoryMovementContainer;
import repository.RuleContainer;
import repository.SalesContainer;
import repository.SalesReceiptContainer;
import service.CalculatePayableService;
import service.CancelReceiptService;
import service.DiscountTaxPolicyService;
import service.SaleService;
import service.VerifyAvailabilityService;

public class SalesFacade {
	private InventoryItemContainer inventoryItemContainer;
	private InventoryMovementContainer inventoryMovementContainer;
	private SalesContainer salesContainer;
	private SalesReceiptContainer salesReceiptContainer;
	private RuleContainer ruleContainer;
	private VerifyAvailabilityService verifyAvailabilityService;
	private DiscountTaxPolicyService discountTaxPolicyService;
	private CalculatePayableService calculatePayableService;
	private SaleService saleService;
	private CancelReceiptService cancelReceiptService;
	private Sale currentSale;

	// receives the shared containers from Main and creates the services, each one after the services it needs
	public SalesFacade(InventoryItemContainer inventoryItemContainer, InventoryMovementContainer inventoryMovementContainer,
			SalesContainer salesContainer, SalesReceiptContainer salesReceiptContainer, RuleContainer ruleContainer) {
		this.inventoryItemContainer = inventoryItemContainer;
		this.inventoryMovementContainer = inventoryMovementContainer;
		this.salesContainer = salesContainer;
		this.salesReceiptContainer = salesReceiptContainer;
		this.ruleContainer = ruleContainer;

		this.verifyAvailabilityService = new VerifyAvailabilityService(this.inventoryItemContainer);
		this.discountTaxPolicyService = new DiscountTaxPolicyService(this.ruleContainer);
		this.calculatePayableService = new CalculatePayableService(this.discountTaxPolicyService);
		this.saleService = new SaleService(this.inventoryItemContainer, this.inventoryMovementContainer, this.salesContainer,
				this.salesReceiptContainer, this.verifyAvailabilityService, this.calculatePayableService);
		this.cancelReceiptService = new CancelReceiptService(this.salesContainer);
	}

	// UC13: starts a new pending sale and keeps it as the current sale
	public Sale startSale() {
		currentSale = saleService.createPending();
		return currentSale;
	}

	// UC13: adds the entered item and quantity to the current sale and returns the item's line
	public SaleItem enterItem(String code, int qty) {
		return saleService.verify(currentSale, code, qty);
	}

	// UC13: removes an item's line from the current sale
	public void removeItem(String code) {
		saleService.removeItem(currentSale, code);
	}

	// UC13: calculates the current sale's amounts and returns the total; the breakdown is on getCurrentSale()
	public BigDecimal requestTotal() {
		return calculatePayableService.calculatePayable(currentSale);
	}

	// UC17: returns true if there is a pending sale to cancel, so the screen can ask for confirmation
	public boolean requestCancellation() {
		return currentSale != null && currentSale.isPending();
	}

	// UC17: cancels the current sale if the salesperson confirmed; if they declined, the sale stays pending
	public void confirmCancellation(boolean confirm) {
		if (confirm) {
			cancelReceiptService.cancelPendingSale(currentSale);
		}
	}

	// UC13: completes the current sale and returns its receipt
	public SalesReceipt confirmSale() {
		return saleService.completeSale(currentSale);
	}

	// UC13: returns the current sale's receipt, or null if the sale wasn't completed
	public SalesReceipt requestReceipt() {
		return salesReceiptContainer.findReceipt(currentSale.getSaleId());
	}

	// these two are for graphical user interface
	public Sale getCurrentSale() {
		return currentSale;
	}

	public ArrayList<InventoryItem> getInventory() {
		return inventoryItemContainer.getItems();
	}
}
