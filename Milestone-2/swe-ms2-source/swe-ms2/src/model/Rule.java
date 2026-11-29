package model;

import java.math.BigDecimal;

public class Rule {
	public enum RuleType { TAX, DISCOUNT }

	private String ruleName;
	private RuleType ruleType;
	private BigDecimal percentage;
	// the application condition: the rule applies when the order's subtotal is at least this amount
	private BigDecimal minimumSubtotal;

	// creates a rule from its unique name, its type, its percentage as a decimal (0.05 = 5%)
	// and the minimum subtotal an order needs for it to apply
	public Rule(String ruleName, RuleType ruleType, BigDecimal percentage, BigDecimal minimumSubtotal) {
		this.ruleName = ruleName;
		this.ruleType = ruleType;
		this.percentage = percentage;
		this.minimumSubtotal = minimumSubtotal;
	}

	public String getRuleName() {
		return ruleName;
	}

	public void setRuleName(String ruleName) {
		this.ruleName = ruleName;
	}

	public RuleType getRuleType() {
		return ruleType;
	}

	public void setRuleType(RuleType ruleType) {
		this.ruleType = ruleType;
	}

	public BigDecimal getPercentage() {
		return percentage;
	}

	public void setPercentage(BigDecimal percentage) {
		this.percentage = percentage;
	}

	public BigDecimal getMinimumSubtotal() {
		return minimumSubtotal;
	}

	public void setMinimumSubtotal(BigDecimal minimumSubtotal) {
		this.minimumSubtotal = minimumSubtotal;
	}

	// returns true if the order's subtotal reaches the rule's minimum
	public boolean appliesTo(BigDecimal subtotal) {
		return subtotal.compareTo(minimumSubtotal) >= 0;
	}

	// returns true if every field is set, the percentage is above 0 (at most 1 for a discount)
	// and the minimum subtotal isn't negative
	public boolean isValid() {
		return ruleName != null && !ruleName.isBlank() && ruleType != null
				&& percentage != null && percentage.signum() > 0
				&& (ruleType == RuleType.TAX || percentage.compareTo(BigDecimal.ONE) <= 0)
				&& minimumSubtotal != null && minimumSubtotal.signum() >= 0;
	}
}
