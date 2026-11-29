package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class Sale {
	// one instance of a sale operation - 1 list/receipt
	public enum SaleStatus { IN_PROGRESS, COMPLETED, CANCELLED }

	private String saleId;
	private LocalDateTime saleDate;
	private SaleStatus status;
	private ArrayList<SaleItem> lines;
	private BigDecimal subtotal;
	private BigDecimal discountAmount;
	private BigDecimal taxAmount;
	private BigDecimal totalAmount;
	private boolean totalCalculated;

	// starts a new pending sale with no lines and all amounts at 0
	public Sale(String saleId) {
		this.saleId = saleId;
		this.saleDate = LocalDateTime.now();
		this.status = SaleStatus.IN_PROGRESS;
		this.lines = new ArrayList<>();
		this.subtotal = BigDecimal.ZERO;
		this.discountAmount = BigDecimal.ZERO;
		this.taxAmount = BigDecimal.ZERO;
		this.totalAmount = BigDecimal.ZERO;
	}

	// adds a line to the sale, or merges it into the item's existing line; clears the calculated total
	public void addItem(SaleItem line) {
		totalCalculated = false;
		for (SaleItem existingLine : lines) {
			if (existingLine.getItem() == line.getItem()) {
				existingLine.addQuantity(line.getQuantity());
				return;
			}
		}
		lines.add(line);
	}

	// removes the line of the item with this ID or barcode, throwing if it isn't in the sale;
	// clears the calculated total
	public void removeItem(String code) {
		SaleItem line = findLine(code);
		if (line == null) {
			throw new IllegalArgumentException("Item " + code + " is not in this sale.");
		}
		lines.remove(line);
		totalCalculated = false;
	}

	// returns the line of the item with this ID or barcode, or null if the item isn't in the sale
	public SaleItem findLine(String code) {
		if (code == null || code.trim().isEmpty()) {
			return null;
		}
		for (SaleItem line : lines) {
			if (code.equals(line.getItem().getItemId()) || code.equals(line.getItem().getBarcode())) {
				return line;
			}
		}
		return null;
	}

	public ArrayList<SaleItem> getLines() {
		return lines;
	}

	public boolean hasLines() {
		return !lines.isEmpty();
	}

	// adds up the line amounts (quantity x unit price) without storing the result
	public BigDecimal calculateSubtotal() {
		BigDecimal sum = BigDecimal.ZERO;
		for (SaleItem line : lines) {
			sum = sum.add(line.calculateSubtotal());
		}
		return sum;
	}

	// stores the subtotal, discount, tax and total, and marks the total as calculated
	public void setAmounts(BigDecimal subtotal, BigDecimal discount, BigDecimal tax, BigDecimal total) {
		this.subtotal = subtotal;
		this.discountAmount = discount;
		this.taxAmount = tax;
		this.totalAmount = total;
		this.totalCalculated = true;
	}

	public boolean isPending() {
		return status == SaleStatus.IN_PROGRESS;
	}

	public boolean isTotalCalculated() {
		return totalCalculated;
	}

	public void cancelSale() {
		status = SaleStatus.CANCELLED;
	}

	public void completeSale() {
		status = SaleStatus.COMPLETED;
	}

	// used when completing or cancelling fails
	public void reopenSale() {
		status = SaleStatus.IN_PROGRESS;
	}

	public String getSaleId() {
		return saleId;
	}

	public LocalDateTime getSaleDate() {
		return saleDate;
	}

	public BigDecimal getSubtotal() {
		return subtotal;
	}

	public BigDecimal getDiscountAmount() {
		return discountAmount;
	}

	public BigDecimal getTaxAmount() {
		return taxAmount;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}
}
