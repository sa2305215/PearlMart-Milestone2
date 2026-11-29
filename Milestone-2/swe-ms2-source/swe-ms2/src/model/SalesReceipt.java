package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class SalesReceipt {
	private String receiptId;
	private String saleId;
	private LocalDateTime issueDate;
	private ArrayList<SaleItem> lines;
	private BigDecimal subtotal;
	private BigDecimal discountAmount;
	private BigDecimal taxAmount;
	private BigDecimal finalAmount;

	// creates the receipt of a completed sale, copying its lines and amounts so later changes can't alter it
	public SalesReceipt(Sale sale) {
		this.saleId = sale.getSaleId();
		this.receiptId = "R-" + saleId;
		this.issueDate = LocalDateTime.now();
		this.lines = new ArrayList<>();
		for (SaleItem line : sale.getLines()) {
			lines.add(new SaleItem(line.getItem(), line.getQuantity(), line.getUnitPrice()));
		}
		this.subtotal = sale.getSubtotal();
		this.discountAmount = sale.getDiscountAmount();
		this.taxAmount = sale.getTaxAmount();
		this.finalAmount = sale.getTotalAmount();
	}

	// builds the receipt text: header, one row per line, then the subtotal, discount, tax and total
	public String generateReceipt() {
		String separator = "-".repeat(43) + "\n";
		StringBuilder text = new StringBuilder();
		text.append("PearlMart Sales Receipt\n");
		text.append("Receipt: ").append(receiptId).append("\n");
		text.append("Sale:    ").append(saleId).append("\n");
		text.append("Date:    ").append(issueDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n");
		text.append(separator);
		for (SaleItem line : lines) {
			text.append(String.format("%-16.16s %3d x %8.2f = %9.2f\n",
					line.getItem().getName(), line.getQuantity(), line.getUnitPrice(), line.calculateSubtotal()));
		}
		text.append(separator);
		text.append(String.format("%-34s%9.2f\n", "Subtotal:", subtotal));
		text.append(String.format("%-34s%9.2f\n", "Discount:", discountAmount));
		text.append(String.format("%-34s%9.2f\n", "Tax:", taxAmount));
		text.append(String.format("%-34s%9.2f\n", "Total:", finalAmount));
		return text.toString();
	}

	public String getSaleId() {
		return saleId;
	}
}
