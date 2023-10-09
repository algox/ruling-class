package org.algorithmx.rulii.ruleset;

import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.ReservedBindings;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.model.UnrulyException;
import org.algorithmx.rulii.lang.condition.Condition;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.rule.Rule;

public final class RuleSetConditions {

    private RuleSetConditions() {
        super();
    }

    public static Condition stopOnPassCount(int count) {
        return Condition.builder().with((RuleSetResult ruleSetResult) ->
                ruleSetResult.getPassed().size() >= count
        )
                .param(0)
                    .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
                .build();
    }

    public static Condition stopWhenOnePasses() {
        return stopOnPassCount(1);
    }

    public static Condition stopOnFailCount(int count) {
        return Condition.builder().with((RuleSetResult ruleSetResult) ->
                        ruleSetResult.getFailed().size() >= count
                )
                .param(0)
                    .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
                .build();
    }

    public static Condition stopWhenOneFails() {
       return stopOnFailCount(1);
    }

    public static Condition stopOnSkipCount(int count) {
        return Condition.builder().with((RuleSetResult ruleSetResult) ->
                        ruleSetResult.getSkipped().size() >= count
                )
                .param(0)
                    .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
                .build();
    }

    public static Condition stopWhenOneFailsOrSKipped() {
        return stopOnFailCount(1).or(stopOnSkipCount(1));
    }

    public static Condition allMustPass() {
        return Condition.builder().with((RuleContext ruleContext, RuleSet ruleSet) -> {
                    boolean result = true;

                    for (Rule rule : ruleSet) {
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
                .param(1)
                    .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
                .build();
    }

    public static Condition oneMustPass() {
        return Condition.builder().with((RuleContext ruleContext, RuleSet ruleSet) -> {
                    boolean result = false;

                    for (Rule rule : ruleSet) {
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
                .param(1)
                    .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
                .build();
    }

    public static Condition noneCanPass() {
        return Condition.builder().with((RuleContext ruleContext, RuleSet ruleSet) -> {
                    int count = 0;

                    for (Rule rule : ruleSet) {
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
                .param(1)
                    .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
                .build();
    }

    public static Condition onlyOneCanPass() {
        return Condition.builder().with((RuleContext ruleContext, RuleSet ruleSet) -> {
                    int count = 0;

                    for (Rule rule : ruleSet) {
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
                .param(1)
                    .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
                .build();
    }
}
