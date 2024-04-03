package org.rulii.trace;

import org.rulii.bind.Binding;
import org.rulii.bind.BindingListener;
import org.rulii.bind.NamedScope;
import org.rulii.lang.action.Action;
import org.rulii.lang.condition.Condition;
import org.rulii.rule.Rule;
import org.rulii.rule.RuleListener;
import org.rulii.rule.RuleResult;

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

    void fireOnPreConditionCheck(Rule rule, Condition condition, boolean result);

    void fireOnConditionCheck(Rule rule, Condition condition, boolean result);

    void fireOnAction(Rule rule, Action action);

    void fireOnRuleError(Rule rule, Exception e);

    void fireOnRuleEnd(Rule rule, RuleResult result, NamedScope ruleScope);
}