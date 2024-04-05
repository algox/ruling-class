package org.rulii.trace;

import org.rulii.bind.Binding;
import org.rulii.bind.BindingListener;
import org.rulii.bind.NamedScope;
import org.rulii.lang.action.Action;
import org.rulii.lang.condition.Condition;
import org.rulii.rule.Rule;
import org.rulii.rule.RuleListener;
import org.rulii.rule.RuleResult;
import org.rulii.ruleset.RuleSet;

public interface Tracer {

    void addBindingListener(BindingListener listener);

    boolean removeBindingListener(BindingListener listener);

    void addRuleListener(RuleListener listener);

    boolean removeRuleListener(RuleListener listener);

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

    void fireOnRuleSetStart(RuleSet ruleSet, NamedScope ruleSetScope);

    void fireOnRuleSetPreConditionCheck(RuleSet rule, Condition condition, boolean result);

    void fireOnRuleSetInitializer(RuleSet rule, Action initializer);

    void fireOnRuleSetFinalizer(RuleSet rule, Action finalizer);
}