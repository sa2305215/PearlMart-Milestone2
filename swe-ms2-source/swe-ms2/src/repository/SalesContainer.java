package repository;

import java.util.ArrayList;
import model.Sale;

public class SalesContainer {
	private ArrayList<Sale> sales;
	private int nextSaleId;

	public SalesContainer() {
		sales = new ArrayList<>();
		nextSaleId = 1;
	}

// new ID
	public String generateSaleId() {
		return "S" + nextSaleId++;
	}

	// records a cancelled sale; returns false if a sale with that ID is already recorded
	public boolean recordCancellation(Sale sale) {
		return store(sale);
	}

	// records a completed sale; returns false if a sale with that ID is already recorded
	public boolean commitCompletedSale(Sale sale) {
		return store(sale);
	}

	// adds the sale unless one with the same ID is already recorded, so each sale is recorded only once
	private boolean store(Sale sale) {
		if (findById(sale.getSaleId()) != null) {
			return false;
		}
		sales.add(sale);
		return true;
	}

	public Sale findById(String saleId) {
		for (Sale sale : sales) {
			if (sale.getSaleId().equals(saleId)) {
				return sale;
			}
		}
		return null;
	}

	public ArrayList<Sale> getAll() {
		return sales;
	}
}
