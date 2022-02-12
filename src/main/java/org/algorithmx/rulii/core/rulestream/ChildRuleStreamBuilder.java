package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.BasicCondition;
import org.algorithmx.rulii.lib.spring.util.Assert;

import java.util.LinkedList;
import java.util.List;

public abstract class ChildRuleStreamBuilder<P extends RuleStreamBuilder, T extends ChildRuleStreamBuilder<P, ?>> extends AbstractRuleStreamBuilder<T> {

    private final P parent;
    private final List<RunnableRuleStream> children = new LinkedList<>();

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

    protected Action getPreAction() {
        return null;
    }

    protected BasicCondition getPreCondition() {
        return null;
    }

    protected Action getPostRunnableAction() {
        return null;
    }

    protected Action getPostAction() {
        return null;
    }

    protected boolean requiresScope() {
        return false;
    }

    public void addChild(int index, RunnableRuleStream child) {
        Assert.notNull(child, "child cannot be null.");
        Assert.isTrue(index >= 0, "index must be >= 0.");
        this.children.add(index, child);
    }

    public void addChild(RunnableRuleStream child) {
        Assert.notNull(child, "child cannot be null.");
        this.children.add(child);
    }

    protected RunnableRuleStream[] getChildren() {
        return children.toArray(new RunnableRuleStream[children.size()]);
    }

    protected RunnableRuleStream<Void> build(Action preAction, BasicCondition preCondition, Action postRunnableAction,
                                             Action postAction, boolean requiresScope, Runnable...items) {
        return new DefaultRunnableRuleStream(preAction, preCondition, postRunnableAction, postAction, requiresScope, items);
    }

    protected RunnableRuleStream<Void> build() {
        return build(getPreAction(), getPreCondition(), getPostRunnableAction(), getPostAction(), requiresScope(), getItems());
    }
}
