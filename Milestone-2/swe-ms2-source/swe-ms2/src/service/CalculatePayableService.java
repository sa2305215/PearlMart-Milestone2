package service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import model.Sale;

public class CalculatePayableService {
	private DiscountTaxPolicyService discountTaxPolicyService;

	// creates the service with the DiscountTaxPolicyService that provides the discount and tax
	public CalculatePayableService(DiscountTaxPolicyService discountTaxPolicyService) {
		this.discountTaxPolicyService = discountTaxPolicyService;
	}

	// UC15: adds up the lines, applies the discount and tax from UC16, stores the amounts in the sale and
	// returns the total; throws if the sale isn't pending or is empty, or if UC16's amounts can't be used
	public BigDecimal calculatePayable(Sale sale) {
		if (!sale.isPending()) {
			throw new IllegalStateException("Sale " + sale.getSaleId() + " is not pending.");
		}
		if (!sale.hasLines()) {
			throw new IllegalStateException("The sale has no items.");
		}

		BigDecimal subtotal = sale.calculateSubtotal();

		BigDecimal[] adjustments = discountTaxPolicyService.applyDiscountAndTax(subtotal);
		if (adjustments == null || adjustments.length != 2 || !isValidAmount(adjustments[0]) || !isValidAmount(adjustments[1])
				|| adjustments[1].compareTo(subtotal) > 0) {
			throw new IllegalStateException("Calculation failed. The discount and tax rules could not be evaluated.");
		}
		BigDecimal tax = adjustments[0].setScale(2, RoundingMode.HALF_UP);
		BigDecimal discount = adjustments[1].setScale(2, RoundingMode.HALF_UP);

		BigDecimal total = subtotal.subtract(discount).add(tax);
		sale.setAmounts(subtotal, discount, tax, total);
		return total;
	}

	// returns true if an amount from UC16 exists and isn't negative
	private boolean isValidAmount(BigDecimal amount) {
		return amount != null && amount.signum() >= 0;
	}
}
