package org.algorithmx.rulii.ruleset;

import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.rule.Rule;

import java.util.Collections;
import java.util.List;

@FunctionalInterface
public interface RuleSetExecutionOrderStrategy {

    RuleSetExecutionOrderStrategy ADD_ORDER = (List<Rule> rules) -> rules;
    RuleSetExecutionOrderStrategy REVERSE_ORDER = (List<Rule> rules) -> {
        Assert.notNull(rules, "rules cannot be null.");
        Collections.reverse(rules);
        return rules;
    };

    RuleSetExecutionOrderStrategy RANDOM_ORDER = (List<Rule> rules) -> {
        Assert.notNull(rules, "rules cannot be null.");
        Collections.shuffle(rules);
        return rules;
    };

    List<Rule> order(List<Rule> rules);
}
