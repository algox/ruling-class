package org.algorithmx.rulii.core.ruleset;

import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.ReservedBindings;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.rule.Rule;

public final class RuleSetConditions {

    private RuleSetConditions() {
        super();
    }

    public static Condition all() {
        return Condition.builder().with((RuleContext ruleContext) -> {
                    RuleSet rules = getRuleSet(ruleContext);
                    boolean result = true;

                    for (Rule rule : rules) {
                        if (!rule.isTrue(ruleContext)) {
                            result = false;
                            break;
                        }
                    }

                    return result;
                })
                .param(0)
                .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
                .build();
    }

    public static Condition any() {
        return Condition.builder().with((RuleContext ruleContext) -> {
                    RuleSet rules = getRuleSet(ruleContext);
                    boolean result = false;

                    for (Rule rule : rules) {
                        if (rule.isTrue(ruleContext)) {
                            result = true;
                            break;
                        }
                    }

                    return result;
                })
                .param(0)
                .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
                .build();
    }

    public static Condition none() {
        return Condition.builder().with((RuleContext ruleContext) -> {
                    RuleSet rules = getRuleSet(ruleContext);
                    int count = 0;

                    for (Rule rule : rules) {
                        if (rule.isTrue(ruleContext)) {
                            count++;
                            break;
                        }
                    }

                    return count == 0;
                })
                .param(0)
                .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
                .build();
    }

    public static Condition onlyOne() {
        return Condition.builder().with((RuleContext ruleContext) -> {
                    RuleSet rules = getRuleSet(ruleContext);
                    int count = 0;

                    for (Rule rule : rules) {
                        if (rule.isTrue(ruleContext)) {
                            count++;
                            break;
                        }
                    }

                    return count == 1;
                })
                .param(0)
                .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
                .build();
    }

    private static RuleSet getRuleSet(RuleContext ruleContext) {
        Binding<RuleSet> ruleSetBinding = ruleContext.getBindings().getBinding(ReservedBindings.RULE_SET.getName());

        if (ruleSetBinding == null || ruleSetBinding.getValue() == null || !(ruleSetBinding.getValue() instanceof RuleSet)) {
            throw new UnrulyException("Illegal RuleSet State [" + ReservedBindings.RULE_SET.getName() + "] not defined.");
        }

        return ruleSetBinding.getValue();
    }
}
