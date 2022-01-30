package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.condition.SimpleCondition;
import org.algorithmx.rulii.core.model.DefinitionAware;
import org.algorithmx.rulii.core.model.MethodDefinition;
import org.algorithmx.rulii.lib.spring.util.Assert;

public abstract class ChildRuleStreamBuilder<P extends RuleStreamBuilder, T extends ChildRuleStreamBuilder<P, ?>> extends AbstractRuleStreamBuilder<T> {

    private final P parent;

    protected ChildRuleStreamBuilder(P parent) {
        super();
        Assert.notNull(parent, "parent cannot be null.");
        this.parent = parent;
    }

    public P getParent() {
        return parent;
    }

    public P end() {
        getParent().run(build());
        return getParent();
    }

    protected String getName() {
        return "anonymous_" + getClass().getSimpleName();
    }

    protected String getDescription() {
        return null;
    }

    protected SimpleCondition getPreCondition() {
        return null;
    }

    protected RuleStream build(String name, String description, SimpleCondition preCondition, Runnable...items) {
        MethodDefinition preConditionDefinition = null;

        if (preCondition != null && preCondition instanceof DefinitionAware) {
            preConditionDefinition = ((DefinitionAware<MethodDefinition>) preCondition).getDefinition();
        }

        RuleStreamDefinition definition = new RuleStreamDefinition(name, description, preConditionDefinition);
        return new DefaultRuleStream(definition, preCondition, items);
    }

    protected RuleStream build() {
        return build(getName(), getDescription(), getPreCondition(), getItems());
    }
}
