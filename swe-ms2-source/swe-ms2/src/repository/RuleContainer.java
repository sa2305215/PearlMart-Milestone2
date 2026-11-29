package repository;

import java.util.ArrayList;

import model.Rule;

public class RuleContainer {
	private ArrayList<Rule> rules;

	public RuleContainer() {
		this.rules = new ArrayList<>();
	}

	// returns the rule with this name, or null if there is none
	public Rule findByName(String ruleName) {
		if (ruleName == null) {
			return null;
		}
		for (Rule rule : rules) {
			if (ruleName.equals(rule.getRuleName())) {
				return rule;
			}
		}
		return null;
	}

	// stores a rule, throwing if its name is already used
	public void add(Rule rule) {
		if (findByName(rule.getRuleName()) != null) {
			throw new IllegalArgumentException("Rule name already exists in the system");
		}
		rules.add(rule);
	}

	public void remove(Rule rule) {
		rules.remove(rule);
	}

	public ArrayList<Rule> getRules() {
		return rules;
	}
}
