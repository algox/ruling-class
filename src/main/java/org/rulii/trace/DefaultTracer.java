package org.rulii.trace;

import org.rulii.bind.Binding;
import org.rulii.bind.BindingListener;
import org.rulii.bind.NamedScope;
import org.rulii.lang.action.Action;
import org.rulii.lang.condition.Condition;
import org.rulii.lib.spring.util.Assert;
import org.rulii.rule.Rule;
import org.rulii.rule.RuleListener;
import org.rulii.rule.RuleResult;
import org.rulii.ruleset.RuleSet;

import java.util.LinkedHashSet;
import java.util.Set;

public class DefaultTracer implements Tracer {

    private final Set<BindingListener> bindingListeners = new LinkedHashSet<>();
    private final Set<RuleListener> ruleListeners = new LinkedHashSet<>();

    public DefaultTracer() {
        super();
    }

    @Override
    public void addBindingListener(BindingListener listener) {
        Assert.notNull(listener, "listener cannot be null.");
        bindingListeners.add(listener);
    }

    @Override
    public boolean removeBindingListener(BindingListener listener) {
        Assert.notNull(listener, "listener cannot be null.");
        return bindingListeners.remove(listener);
    }

    @Override
    public void addRuleListener(RuleListener listener) {
        Assert.notNull(listener, "listener cannot be null.");
        ruleListeners.add(listener);
    }

    @Override
    public boolean removeRuleListener(RuleListener listener) {
        Assert.notNull(listener, "listener cannot be null.");
        return ruleListeners.remove(listener);
    }

    @Override
    public void fireOnBind(Binding<?> binding) {
        Assert.notNull(binding, "binding cannot be null.");
        bindingListeners.forEach(listener -> listener.onBind(binding));
    }

    @Override
    public void fireOnScopeAdd(String name) {
        Assert.hasText(name, "name cannot be null.");
        bindingListeners.forEach(listener -> listener.onScopeAdd(name));
    }

    @Override
    public void fireOnScopeRemove(NamedScope scope) {
        Assert.notNull(scope, "scope cannot be null.");
        bindingListeners.forEach(listener -> listener.onScopeRemove(scope));
    }

    @Override
    public void fireOnChange(Binding<?> binding, Object oldValue, Object newValue) {
        Assert.notNull(binding, "binding cannot be null.");
        bindingListeners.forEach(listener -> listener.onChange(binding, oldValue, newValue));
    }

    @Override
    public void fireOnRuleStart(Rule rule, NamedScope ruleScope) {
        Assert.notNull(rule, "rule cannot be null.");
        Assert.notNull(ruleScope, "scope cannot be null.");
        ruleListeners.forEach(listener -> listener.onRuleStart(rule, ruleScope));
    }

    @Override
    public void fireOnRulePreConditionCheck(Rule rule, Condition condition, boolean result) {
        Assert.notNull(rule, "rule cannot be null.");
        Assert.notNull(condition, "condition cannot be null.");
        ruleListeners.forEach(listener -> listener.onPreConditionCheck(rule, condition, result));
    }

    @Override
    public void fireOnRuleConditionCheck(Rule rule, Condition condition, boolean result) {
        Assert.notNull(rule, "rule cannot be null.");
        Assert.notNull(condition, "condition cannot be null.");
        ruleListeners.forEach(listener -> listener.onConditionCheck(rule, condition, result));
    }

    @Override
    public void fireOnRuleAction(Rule rule, Action action) {
        Assert.notNull(rule, "rule cannot be null.");
        Assert.notNull(action, "action cannot be null.");
        ruleListeners.forEach(listener -> listener.onAction(rule, action));
    }

    @Override
    public void fireOnRuleOtherwiseAction(Rule rule, Action action) {
        Assert.notNull(rule, "rule cannot be null.");
        Assert.notNull(action, "action cannot be null.");
        ruleListeners.forEach(listener -> listener.onOtherwiseAction(rule, action));
    }

    @Override
    public void fireOnRuleError(Rule rule, Exception e) {
        Assert.notNull(rule, "rule cannot be null.");
        Assert.notNull(e, "e cannot be null.");
        ruleListeners.forEach(listener -> listener.onRuleError(rule, e));
    }

    @Override
    public void fireOnRuleEnd(Rule rule, RuleResult result, NamedScope ruleScope) {
        Assert.notNull(rule, "rule cannot be null.");
        Assert.notNull(ruleScope, "scope cannot be null.");
        ruleListeners.forEach(listener -> listener.onRuleEnd(rule, result, ruleScope));
    }

    @Override
    public void fireOnRuleSetStart(RuleSet ruleSet, NamedScope ruleSetScope) {

    }

    @Override
    public void fireOnRuleSetPreConditionCheck(RuleSet rule, Condition condition, boolean result) {

    }

    @Override
    public void fireOnRuleSetInitializer(RuleSet rule, Action initializer) {

    }

    @Override
    public void fireOnRuleSetFinalizer(RuleSet rule, Action finalizer) {

    }
}
