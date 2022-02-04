package org.algorithmx.rulii.core.rulestream.loop;

import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.context.RuleContextBuilder;
import org.algorithmx.rulii.core.function.Function;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStream;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamExecutionException;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.lib.spring.util.StringUtils;

public class ForEachStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, ForEachStreamBuilder<P>> {

    private String iterableName = null;
    private Function iterableSupplier = null;
    private final String itemName;

    public ForEachStreamBuilder(P parent, String iterableName, String itemName) {
        super(parent);
        Assert.isTrue(StringUtils.hasText(iterableName), "Invalid collection name [" + iterableName + "]");
        Assert.isTrue(StringUtils.hasText(itemName), "Invalid item name [" + itemName + "]");
        this.iterableName = iterableName;
        this.itemName = itemName;
    }

    public ForEachStreamBuilder(P parent, Function iterableSupplier, String itemName) {
        super(parent);
        Assert.notNull(iterableSupplier, "iterableSupplier cannot be null.");
        Assert.isTrue(StringUtils.hasText(itemName), "Invalid item name [" + itemName + "]");
        this.iterableSupplier = iterableSupplier;
        this.itemName = itemName;
    }

    @Override
    public ForEachStreamBuilder<P> getBuilder() {
        return this;
    }

    public String getIterableName() {
        return iterableName;
    }

    public Function getIterableSupplier() {
        return iterableSupplier;
    }

    public String getItemName() {
        return itemName;
    }

    public RuleStreamBuilder endForEach() {
        return getParent();
    }

    @Override
    protected RuleStream build() {
        RuleStream stream = super.build();

        Action forEachAction = Action.builder()
                .with((RuleContext ctx) -> {
                    Object collection = iterableName != null
                            ? ctx.getBindings().getValue(iterableName)
                            : iterableSupplier.run(ctx);

                    if (!(collection instanceof Iterable)) {
                        throw new RuleStreamExecutionException("ForEach Action requires an Iterable value. Given [" + collection.getClass() + "]");
                    }

                    for (Object item : (Iterable<? extends Object>) collection) {
                        Bindings scope = ctx.getBindings().addScope();
                        scope.bind(getItemName(), item);
                        stream.run(ctx);
                        ctx.getBindings().removeScope(scope);
                    }

                })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        return build(getName(), getDescription(), null, null, forEachAction);
    }
}
