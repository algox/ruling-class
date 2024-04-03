package org.rulii.rule;

import org.rulii.bind.Bindings;
import org.rulii.bind.NamedScope;
import org.rulii.lang.action.Action;
import org.rulii.lang.condition.Condition;

public interface RuleListener {

    default void onRuleStart(Rule rule, NamedScope ruleScope) {}

    default void onPreConditionCheck(Rule rule, Condition condition, boolean result) {}

    default void onConditionCheck(Rule rule, Condition condition, boolean result) {};

    default void onAction(Rule rule, Action action) {};

    default void onRuleError(Rule rule, Exception e) {};

    default void onRuleEnd(Rule rule, RuleResult result, NamedScope ruleScope) {}
}
