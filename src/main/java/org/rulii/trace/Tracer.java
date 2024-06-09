package org.rulii.trace;

import org.rulii.bind.Binding;
import org.rulii.bind.BindingListener;
import org.rulii.bind.NamedScope;
import org.rulii.lang.action.Action;
import org.rulii.lang.condition.Condition;
import org.rulii.lang.function.Function;
import org.rulii.rule.Rule;
import org.rulii.rule.RuleListener;
import org.rulii.rule.RuleResult;
import org.rulii.ruleset.RuleSet;
import org.rulii.ruleset.RuleSetListener;
import org.rulii.ruleset.RuleSetExecutionStatus;

public interface Tracer {

    void addBindingListener(BindingListener listener);

    boolean removeBindingListener(BindingListener listener);

    void addRuleListener(RuleListener listener);

    boolean removeRuleListener(RuleListener listener);

    void addRuleSetListener(RuleSetListener listener);

    boolean removeRuleSetListener(RuleSetListener listener);

    void fireOnBind(Binding<?> binding);

    void fireOnScopeAdd(String name);

    void fireOnScopeRemove(NamedScope scope);

    void fireOnChange(Binding<?> binding, Object oldValue, Object newValue);

    void fireOnRuleStart(Rule rule, NamedScope ruleScope);

    void fireOnRulePreConditionCheck(Rule rule, Condition condition, boolean result);

    void fireOnRuleConditionCheck(Rule rule, Condition condition, boolean result);

    void fireOnRuleAction(Rule rule, Action action);

    void fireOnRuleOtherwiseAction(Rule rule, Action action);

    void fireOnRuleError(Rule rule, Exception e);

    void fireOnRuleEnd(Rule rule, RuleResult result, NamedScope ruleScope);

    void fireOnRuleSetStart(RuleSet<?> ruleSet, NamedScope ruleSetScope);

    void fireOnRuleSetPreConditionCheck(RuleSet<?> ruleSet, Condition condition, boolean result);

    void fireOnRuleSetInitializer(RuleSet<?> ruleSet, Action initializer);

    void fireOnRuleSetRuleRun(RuleSet<?> ruleSet, Rule rule, RuleResult executionResult, RuleSetExecutionStatus status);

    void fireOnRuleSetStop(RuleSet<?> ruleSet, Condition stopCondition, RuleSetExecutionStatus status);

    void fireOnRuleSetFinalizer(RuleSet<?> ruleSet, Action finalizer);

    void fireOnRuleSetResult(RuleSet<?> ruleSet, Function<?> resultExtractor, RuleSetExecutionStatus status);
}