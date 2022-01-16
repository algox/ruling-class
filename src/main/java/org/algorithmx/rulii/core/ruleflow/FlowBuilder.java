package org.algorithmx.rulii.core.ruleflow;

import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.BindingDeclaration;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.action.ActionBuilder;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.rule.Rule;
import org.algorithmx.rulii.core.ruleset.RuleSet;
import org.algorithmx.rulii.lib.spring.util.Assert;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

public interface FlowBuilder {

    FlowBuilder run(Runnable runnable);

    FlowBuilder run(int index, Runnable runnable);

    FlowBuilder run(Collection<Runnable> runnables);

    FlowBuilder run(int index, Collection<Runnable> runnables);

    <T extends FlowBuilder> T getBuilder();

    default <T extends FlowBuilder> T run(Runnable...runnables) {
        Assert.notNull(runnables, "runnables cannot be null");
        run(Arrays.asList(runnables));
        return (T) this;
    }

    default <T extends FlowBuilder> T run(int index, Runnable...runnables) {
        Assert.notNull(runnables, "runnables cannot be null");
        Assert.isTrue(index >= 0, "index must be >= 0");
        run(index, Arrays.asList(runnables));
        return (T) this;
    }

    default <T extends FlowBuilder> T rule(Rule rule) {
        Assert.notNull(rule, "rule cannot be null");
        run(rule);
        return (T) this;
    }

    default <T extends FlowBuilder> T rule(int index, Rule rule) {
        Assert.notNull(rule, "rule cannot be null");
        Assert.isTrue(index >= 0, "index must be >= 0");
        run(index, rule);
        return (T) this;
    }

    default <T extends FlowBuilder> T rules(Rule...rules) {
        Assert.notNull(rules, "rules cannot be null");
        run(Arrays.asList(rules));
        return (T) this;
    }

    default <T extends FlowBuilder> T rules(int index, Rule...rules) {
        Assert.notNull(rules, "rules cannot be null");
        Assert.isTrue(index >= 0, "index must be >= 0");
        run(Arrays.asList(rules));
        return (T) this;
    }

    default <T extends FlowBuilder> T rules(Collection<Rule> rules) {
        Assert.notNull(rules, "rules cannot be null");
        run(new ArrayList<>(rules));
        return (T) this;
    }

    default <T extends FlowBuilder> T rules(int index, Collection<Rule> rules) {
        Assert.notNull(rules, "rules cannot be null");
        Assert.isTrue(index >= 0, "index must be >= 0");
        run(index, new ArrayList<>(rules));
        return (T) this;
    }

    default <T extends FlowBuilder> T rules(RuleSet rules) {
        Assert.notNull(rules, "rules");
        run(rules);
        return (T) this;
    }

    default <T extends FlowBuilder> T rules(int index, RuleSet rules) {
        Assert.notNull(rules, "rules");
        run(index, rules);
        return (T) this;
    }

    default <T extends FlowBuilder> T bind(Binding binding) {
        Assert.notNull("binding", "binding cannot be null.");

        Action bindingAction = ActionBuilder.with((RuleContext ctx) -> {
                    ctx.getBindings().bind(binding);
                })
                .param(0)
                .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
                .build();

        run(bindingAction);

        return (T) this;
    }

    default <T extends FlowBuilder> T bind(BindingDeclaration...bindings) {
        Assert.notNull("binding", "bindings cannot be null.");

        Action bindingAction = ActionBuilder.with((RuleContext ctx) -> {
                    ctx.getBindings().bind(bindings);
                })
                .param(0)
                .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
                .build();

        run(bindingAction);

        return (T) this;
    }

    default <T extends FlowBuilder> T iff(Condition condition) {
        return (T) this;
    }

    default <T extends FlowBuilder> T endIff() {
        return (T) this;
    }
}
