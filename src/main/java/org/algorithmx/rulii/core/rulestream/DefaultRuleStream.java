package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.condition.SimpleCondition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.model.DefinitionAware;
import org.algorithmx.rulii.lib.spring.util.Assert;

public class DefaultRuleStream implements RuleStream, DefinitionAware<RuleStreamDefinition> {

    private final RuleStreamDefinition definition;
    private final Runnable[] ruleStreamItems;
    private final SimpleCondition preCondition;

    public DefaultRuleStream(RuleStreamDefinition definition,
                             SimpleCondition preCondition,
                             Runnable...ruleStreamItems) {
        super();
        Assert.notNull(definition, "definition cannot be null");
        this.definition = definition;
        this.ruleStreamItems = ruleStreamItems != null ? ruleStreamItems : new Runnable[0];
        this.preCondition = preCondition;
        Assert.notNullArray(ruleStreamItems, "ruleStreamItems");
    }

    @Override
    public Void run() throws RuleStreamExecutionException {
        return null;
    }

    @Override
    public Void run(RuleContext context) throws RuleStreamExecutionException {
        return null;
    }

    protected Bindings createRuleStreamScope(RuleContext context) {
        return context.getBindings().addScope(getName() + "-scope");
    }

    protected void removeRuleStreamScope(RuleContext context, Bindings target) {
        context.getBindings().removeScope(target);
    }

    /*protected ExecutionEvent<RuleSetExecution> createEvent(EventType eventType, Object executingElement) {
        RuleSetExecution ruleExecution = new RuleSetExecution( this, executingElement);
        return new ExecutionEvent<>(eventType, ruleExecution);
    }*/

    @Override
    public RuleStreamDefinition getDefinition() {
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
    public SimpleCondition getPreCondition() {
        return preCondition;
    }

    @Override
    public Runnable[] getItems() {
        return ruleStreamItems;
    }
}
