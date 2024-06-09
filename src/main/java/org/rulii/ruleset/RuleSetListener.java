package org.rulii.ruleset;

import org.rulii.bind.NamedScope;
import org.rulii.lang.action.Action;
import org.rulii.lang.condition.Condition;
import org.rulii.lang.function.Function;
import org.rulii.rule.Rule;
import org.rulii.rule.RuleResult;

public interface RuleSetListener {

    void onRuleSetStart(RuleSet<?> ruleSet, NamedScope ruleSetScope);

    void onRuleSetPreConditionCheck(RuleSet<?> ruleSet, Condition condition, boolean result);

    void onRuleSetInitializer(RuleSet<?> ruleSet, Action initializer);

    void onRuleSetRuleRun(RuleSet<?> ruleSet, Rule rule, RuleResult executionResult, RuleSetExecutionStatus status);

    void onRuleSetStop(RuleSet<?> ruleSet, Condition stopCondition, RuleSetExecutionStatus status);

    void onRuleSetFinalizer(RuleSet<?> ruleSet, Action finalizer);

    void onRuleSetResult(RuleSet<?> ruleSet, Function<?> resultExtractor, RuleSetExecutionStatus status);
}
