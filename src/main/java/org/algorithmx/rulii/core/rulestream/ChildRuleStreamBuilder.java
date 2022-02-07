package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.BasicCondition;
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

    protected P end() {
        getParent().run(build());
        return getParent();
    }

    protected BasicCondition getPreCondition() {
        return null;
    }

    protected Action getPostAction() {
        return null;
    }

    protected RunnableRuleStream<Void> build(BasicCondition preCondition, Action postAction, Runnable...items) {
        return new DefaultRunnableRuleStream(preCondition, postAction, items);
    }

    protected RunnableRuleStream<Void> build() {
        return build(getPreCondition(), getPostAction(), getItems());
    }
}
