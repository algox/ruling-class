package org.algorithmx.rulii.core.rulestream.iff;

import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.BasicCondition;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RunnableRuleStream;
import org.algorithmx.rulii.lib.spring.util.Assert;

import java.util.LinkedList;
import java.util.List;

public class IffElseIfElseBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, IffElseIfElseBuilder<P>> {

    public static final String IFF_BINDING_NAME = "iffStatus";

    private final Condition condition;
    private final List<RunnableRuleStream> children = new LinkedList<>();

    public IffElseIfElseBuilder(P parent, Condition condition) {
        super(parent);
        this.condition = condition;
    }

    @Override
    public IffElseIfElseBuilder<P> getBuilder() {
        return this;
    }

    public P endIff() {
        return end();
    }

    public ElseIffStreamBuilder<P> elseIff(BasicCondition condition) {
        return new ElseIffStreamBuilder(getBuilder(), condition);
    }

    public ElseeStreamBuilder<P> elsee() {
        return new ElseeStreamBuilder(getBuilder());
    }

    @Override
    protected Action getPreAction() {
        return iffPreAction();
    }

    @Override
    protected BasicCondition getPreCondition() {
            return condition;
    }

    @Override
    protected Action getPostRunnableAction() {
        return iffRunnablePostAction();
    }

    @Override
    protected boolean requiresScope() {
        return true;
    }

    protected void addChild(RunnableRuleStream child) {
        Assert.notNull(child, "child cannot be null.");
        this.children.add(child);
    }

    @Override
    protected RunnableRuleStream<Void> build() {
        this.children.add(0, build(null, getPreCondition(), getPostRunnableAction(), null, false, getItems()));
        RunnableRuleStream<Void> result = build(getPreAction(), null, null, null, true, children.toArray(new RunnableRuleStream[children.size()]));
        return result;
    }

    private static final Action iffPreAction() {
        return Action.builder().build((RuleContext ruleContext) -> {
            ruleContext.getBindings().bind(IffElseIfElseBuilder.IFF_BINDING_NAME, true);
        });
    }

    static final Condition iffConditionCheck() {
        return Condition.builder().build((RuleContext ruleContext) -> {
            Binding<Boolean> iffBinding = ruleContext.getBindings().getBinding(IffElseIfElseBuilder.IFF_BINDING_NAME);

            if (iffBinding == null || iffBinding.getValue() == null || !(iffBinding.getValue() instanceof Boolean)) {
                throw new UnrulyException("Illegal IFF State [" + IffElseIfElseBuilder.IFF_BINDING_NAME + "] not defined.");
            }

            return iffBinding.getValue();
        });
    }

    static final Action iffRunnablePostAction() {
        return Action.builder().build((RuleContext ruleContext) -> {
            Binding<Boolean> iffBinding = ruleContext.getBindings().getBinding(IffElseIfElseBuilder.IFF_BINDING_NAME);

            if (iffBinding == null || iffBinding.getValue() == null || !(iffBinding.getValue() instanceof Boolean)) {
                throw new UnrulyException("Illegal IFF State [" + IffElseIfElseBuilder.IFF_BINDING_NAME + "] not defined.");
            }

            iffBinding.setValue(false);
        });
    }
}
