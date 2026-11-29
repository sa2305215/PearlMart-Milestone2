package service;

import model.Sale;
import repository.SalesContainer;

public class CancelReceiptService {
	private SalesContainer salesContainer;

	// creates the service with the shared SalesContainer, where cancelled sales are recorded
	public CancelReceiptService(SalesContainer salesContainer) {
		this.salesContainer = salesContainer;
	}

	// UC17: cancels a pending sale and records it with its lines, without touching the stock;
	// if recording fails, the sale goes back to pending and an exception is thrown
	public void cancelPendingSale(Sale sale) {
		if (sale == null || !sale.isPending()) {
			throw new IllegalStateException("There is no pending sale to cancel.");
		}
		sale.cancelSale();
		try {
			if (!salesContainer.recordCancellation(sale)) {
				throw new IllegalStateException("Sale " + sale.getSaleId() + " is already recorded.");
			}
		} catch (RuntimeException e) {
			sale.reopenSale();
			throw new IllegalStateException("Sale " + sale.getSaleId() + " could not be cancelled, so it is still pending. " + e.getMessage(), e);
		}
	}
}
