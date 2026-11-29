package service;

import java.util.ArrayList;
import model.InventoryMovement;
import model.InventoryMovement.MovementType;
import model.Sale;
import model.SaleItem;
import model.SalesReceipt;
import repository.InventoryItemContainer;
import repository.InventoryMovementContainer;
import repository.SalesContainer;
import repository.SalesReceiptContainer;

public class SaleService {
	private InventoryItemContainer inventoryItemContainer;
	private InventoryMovementContainer inventoryMovementContainer;
	private SalesContainer salesContainer;
	private SalesReceiptContainer salesReceiptContainer;
	private VerifyAvailabilityService verifyAvailabilityService;
	private CalculatePayableService calculatePayableService;

	// creates the service with the shared containers and the UC14 and UC15 services
	public SaleService(InventoryItemContainer inventoryItemContainer, InventoryMovementContainer inventoryMovementContainer,
			SalesContainer salesContainer, SalesReceiptContainer salesReceiptContainer,
			VerifyAvailabilityService verifyAvailabilityService, CalculatePayableService calculatePayableService) {
		this.inventoryItemContainer = inventoryItemContainer;
		this.inventoryMovementContainer = inventoryMovementContainer;
		this.salesContainer = salesContainer;
		this.salesReceiptContainer = salesReceiptContainer;
		this.verifyAvailabilityService = verifyAvailabilityService;
		this.calculatePayableService = calculatePayableService;
	}

	// starts a new pending sale with the next sale ID; it is recorded only once completed or cancelled
	public Sale createPending() {
		return new Sale(salesContainer.generateSaleId());
	}

	// checks entered item and qty through UC14, counting what is already in the sale,
	// and adds the line to the pending sale; returns the item's line as it is now
	public SaleItem verify(Sale sale, String code, int qty) {
		checkPending(sale);

		SaleItem line = verifyAvailabilityService.verifyAvailability(code, qty);
		SaleItem existingLine = sale.findLine(code);
		if (existingLine != null) {
			line.getItem().verifyAvailability(existingLine.getQuantity() + qty);
		}
		sale.addItem(line);
		return sale.findLine(code);
	}

	public void removeItem(Sale sale, String code) {
		checkPending(sale);
		sale.removeItem(code);
	}

	// gets the total, rechecks and deducts the stock, then records the movements,
	// receipt and sale; if a step after the checks fails, it is all undone and CommitFailedException is thrown
	public SalesReceipt completeSale(Sale sale) {
		checkPending(sale);
		if (!sale.hasLines()) {
			throw new IllegalStateException("The sale has no items.");
		}

		calculatePayableService.calculatePayable(sale);

		inventoryItemContainer.recheckStock(sale.getLines());

		ArrayList<SaleItem> deductedLines = new ArrayList<>();
		ArrayList<InventoryMovement> movements = new ArrayList<>();
		SalesReceipt receipt = null;
		try {
			for (SaleItem line : sale.getLines()) {
				line.getItem().decrementQuantity(line.getQuantity());
				deductedLines.add(line);
				movements.add(new InventoryMovement(inventoryMovementContainer.generateMovementId(),
						line.getItem().getItemId(), line.getQuantity(), MovementType.SALE));
			}
			inventoryMovementContainer.addAll(movements);

			sale.completeSale();

			receipt = new SalesReceipt(sale);
			salesReceiptContainer.add(receipt);

			if (!salesContainer.commitCompletedSale(sale)) {
				throw new IllegalStateException("Sale " + sale.getSaleId() + " is already recorded.");
			}
			return receipt;
		} catch (RuntimeException e) {
			rollBack(sale, deductedLines, movements, receipt);
			throw new CommitFailedException("Sale " + sale.getSaleId() + " could not be completed, so nothing was changed. " + e.getMessage(), e);
		}
	}

	// undoes a failed completion: puts the stock back, removes the movements and receipt, and reopens the sale
	private void rollBack(Sale sale, ArrayList<SaleItem> deductedLines, ArrayList<InventoryMovement> movements, SalesReceipt receipt) {
		for (SaleItem line : deductedLines) {
			line.getItem().updateItemWithAddedQuantity(line.getQuantity());
		}
		inventoryMovementContainer.removeAll(movements);
		if (receipt != null) {
			salesReceiptContainer.remove(receipt);
		}
		sale.reopenSale();
	}

	private void checkPending(Sale sale) {
		if (!sale.isPending()) {
			throw new IllegalStateException("Sale " + sale.getSaleId() + " is not pending.");
		}
	}

	public static class CommitFailedException extends RuntimeException {
		private static final long serialVersionUID = 1L;

		public CommitFailedException(String message, Throwable cause) {
			super(message, cause);
		}
	}
}
