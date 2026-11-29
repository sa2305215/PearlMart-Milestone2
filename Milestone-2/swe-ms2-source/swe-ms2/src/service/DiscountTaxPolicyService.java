package service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import model.Rule;
import model.Rule.RuleType;
import repository.RuleContainer;

public class DiscountTaxPolicyService {
	private RuleContainer ruleContainer;

	// creates the service with the shared RuleContainer and loads the store's rules into it
	public DiscountTaxPolicyService(RuleContainer ruleContainer) {
		this.ruleContainer = ruleContainer;
		loadRules();
	}

	// adds the store's starting rules if the container is still empty;
	// after that, rules are added, changed or removed through the container
	private void loadRules() {
		if (ruleContainer.getRules().isEmpty()) {
			ruleContainer.add(new Rule("BULK_DISCOUNT", RuleType.DISCOUNT, new BigDecimal("0.10"), new BigDecimal("100.00")));
			ruleContainer.add(new Rule("VAT", RuleType.TAX, new BigDecimal("0.05"), BigDecimal.ZERO));
		}
	}

	// UC16: applies the matching rules to the subtotal, discounts first and then taxes on the discounted amount;
	// returns { tax, discount } in cents, or throws PolicyException if the rules are missing or invalid
	public BigDecimal[] applyDiscountAndTax(BigDecimal subtotal) {
		if (subtotal == null || subtotal.signum() < 0) {
			throw new IllegalArgumentException("Invalid value. The subtotal must be 0 or more.");
		}
		ArrayList<Rule> rules = ruleContainer.getRules();
		if (rules.isEmpty()) {
			throw new PolicyException("No discount and tax rules are defined.");
		}
		for (Rule rule : rules) {
			if (!rule.isValid()) {
				throw new PolicyException("The rule " + rule.getRuleName() + " is invalid. It needs a name, a type, a percentage above 0"
						+ " (at most 1 for a discount) and a minimum subtotal of 0 or more.");
			}
		}

		BigDecimal discountRate = BigDecimal.ZERO;
		BigDecimal taxRate = BigDecimal.ZERO;
		for (Rule rule : rules) {
			if (rule.appliesTo(subtotal)) {
				if (rule.getRuleType() == RuleType.DISCOUNT) {
					discountRate = discountRate.add(rule.getPercentage());
				} else {
					taxRate = taxRate.add(rule.getPercentage());
				}
			}
		}
		if (discountRate.compareTo(BigDecimal.ONE) > 0) {
			throw new PolicyException("The discounts that apply add up to more than 100%.");
		}
		BigDecimal discount = subtotal.multiply(discountRate).setScale(2, RoundingMode.HALF_UP);
		BigDecimal tax = subtotal.subtract(discount).multiply(taxRate).setScale(2, RoundingMode.HALF_UP);

		return new BigDecimal[] { tax, discount };
	}

	public static class PolicyException extends RuntimeException {
		private static final long serialVersionUID = 1L;

		// creates the error reported when the discount and tax rules are missing or invalid
		public PolicyException(String message) {
			super(message);
		}
	}
}
