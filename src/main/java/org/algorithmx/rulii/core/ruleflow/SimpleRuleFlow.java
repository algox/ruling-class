package org.algorithmx.rulii.core.ruleflow;

import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.model.DefinitionAware;
import org.algorithmx.rulii.core.ruleset.RuleSetDefinition;
import org.algorithmx.rulii.core.ruleset.RuleSetResult;
import org.algorithmx.rulii.event.EventType;
import org.algorithmx.rulii.event.ExecutionEvent;
import org.algorithmx.rulii.event.RuleSetExecution;
import org.algorithmx.rulii.lib.spring.util.Assert;

import java.util.Arrays;
import java.util.Iterator;

public class SimpleRuleFlow implements RuleFlow, DefinitionAware<RuleFlowDefinition> {

    private final RuleFlowDefinition definition;
    private final Runnable[] ruleFlowItems;
    private final Condition preCondition;
    private final Condition stopCondition;

    public SimpleRuleFlow(RuleFlowDefinition definition,
                        Condition preCondition, Condition stopCondition,
                        Runnable...ruleFlowItems) {
        super();
        Assert.notNull(definition, "definition cannot be null");
        this.definition = definition;
        this.ruleFlowItems = ruleFlowItems != null ? ruleFlowItems : new Runnable[0];
        this.preCondition = preCondition;
        this.stopCondition = stopCondition;
        Assert.notNullArray(ruleFlowItems, "ruleFlowItems");
    }

    @Override
    public Void run(RuleContext context) throws RuleFlowExecutionException {
        return null;
    }

    protected Bindings createRuleFlowScope(RuleContext context) {
        return context.getBindings().addScope(getName() + "-scope");
    }

    protected void removeRuleFlowScope(RuleContext context, Bindings target) {
        context.getBindings().removeScope(target);
    }

    /*protected ExecutionEvent<RuleSetExecution> createEvent(EventType eventType, Object executingElement) {
        RuleSetExecution ruleExecution = new RuleSetExecution( this, executingElement);
        return new ExecutionEvent<>(eventType, ruleExecution);
    }*/

    @Override
    public RuleFlowDefinition getDefinition() {
        return definition;
    }

    @Override
    public String getName() {
        return getDefinition().getName();
    }

    @Override
    public String getDescription() {
        return getDefinition().getDescription();
    }

    @Override
    public Condition getPreCondition() {
        return preCondition;
    }

    @Override
    public Condition getStopCondition() {
        return stopCondition;
    }

    @Override
    public int size() {
        return getRuleFlowItems().length;
    }

    @Override
    public Runnable[] getRuleFlowItems() {
        return ruleFlowItems;
    }

    @Override
    public Iterator<Runnable> iterator() {
        return Arrays.stream(getRuleFlowItems()).iterator();
    }
}
