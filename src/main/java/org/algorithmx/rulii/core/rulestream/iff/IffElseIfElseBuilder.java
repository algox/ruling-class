package org.algorithmx.rulii.core.rulestream.iff;

import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.PromiscuousBinder;
import org.algorithmx.rulii.bind.ReservedBindings;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.BasicCondition;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RunnableRuleStream;

import static org.algorithmx.rulii.core.action.Actions.action;
import static org.algorithmx.rulii.core.condition.Conditions.condition;

public class IffElseIfElseBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, IffElseIfElseBuilder<P>> {

    private final Condition condition;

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

    @Override
    protected RunnableRuleStream<Void> build() {
        addChild(0, build(null, getPreCondition(), getPostRunnableAction(), null, false, getItems()));
        RunnableRuleStream<Void> result = build(getPreAction(), null, null, null,
                true, getChildren());
        return result;
    }

    private static final Action iffPreAction() {
        return action((RuleContext ruleContext) -> {

            if (!(ruleContext.getBindings().getCurrentScope() instanceof PromiscuousBinder)) {
                throw new UnrulyException("IllegalState CurrentScope not PromiscuousBinder");
            }

            ((PromiscuousBinder) (ruleContext.getBindings().getCurrentScope()))
                    .promiscuousBind(Binding.builder().with(ReservedBindings.IFF_STREAM_STATUS.getName()).value(true).build());
        });
    }

    static final Condition iffConditionCheck() {
        return condition((RuleContext ruleContext) -> {
            Binding<Boolean> iffBinding = ruleContext.getBindings().getBinding(ReservedBindings.IFF_STREAM_STATUS.getName());

            if (iffBinding == null || iffBinding.getValue() == null || !(iffBinding.getValue() instanceof Boolean)) {
                throw new UnrulyException("Illegal iff State [" + ReservedBindings.IFF_STREAM_STATUS.getName() + "] not defined.");
            }

            return iffBinding.getValue();
        });
    }

    static final Action iffRunnablePostAction() {
        return action((RuleContext ruleContext) -> {
            Binding<Boolean> iffBinding = ruleContext.getBindings().getBinding(ReservedBindings.IFF_STREAM_STATUS.getName());

            if (iffBinding == null || iffBinding.getValue() == null || !(iffBinding.getValue() instanceof Boolean)) {
                throw new UnrulyException("Illegal iff State [" + ReservedBindings.IFF_STREAM_STATUS.getName() + "] not defined.");
            }

            iffBinding.setValue(false);
        });
    }
}
