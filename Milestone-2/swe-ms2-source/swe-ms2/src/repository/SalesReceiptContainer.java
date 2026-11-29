package repository;

import java.util.ArrayList;
import model.SalesReceipt;

public class SalesReceiptContainer {
	private ArrayList<SalesReceipt> receipts;

	public SalesReceiptContainer() {
		receipts = new ArrayList<>();
	}

	public void add(SalesReceipt receipt) {
		if (findReceipt(receipt.getSaleId()) != null) {
			throw new IllegalArgumentException("A receipt for this sale already exists in the system");
		}
		receipts.add(receipt);
	}

	// returns the receipt of the sale by sale ID
	public SalesReceipt findReceipt(String saleId) {
		for (SalesReceipt receipt : receipts) {
			if (receipt.getSaleId().equals(saleId)) {
				return receipt;
			}
		}
		return null;
	}

	public void remove(SalesReceipt receipt) {
		receipts.remove(receipt);
	}

	public ArrayList<SalesReceipt> getReceipts() {
		return receipts;
	}
}
