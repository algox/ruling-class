package org.algorithmx.rulii.core.rule;

import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.bind.match.ParameterMatch;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.validation.RuleViolation;
import org.algorithmx.rulii.validation.RuleViolationBuilder;
import org.algorithmx.rulii.validation.RuleViolations;
import org.algorithmx.rulii.validation.Severity;

public class ValidationRuleBuilder<T> extends LambdaBasedRuleBuilder<T> {

    private String errorCode;
    private Severity severity;
    private String errorMessage;
    private String defaultMessage;

    public ValidationRuleBuilder(String name, String description, String errorCode) {
        super(name, description);
        errorCode(errorCode);
    }

    public ValidationRuleBuilder<T> errorCode(String errorCode) {
        Assert.notNull(errorCode, "errorCode cannot be null.");
        this.errorCode = errorCode;
        return this;
    }

    public ValidationRuleBuilder<T> severity(Severity severity) {
        Assert.notNull(severity, "severity cannot be null.");
        this.severity = severity;
        return this;
    }

    public ValidationRuleBuilder<T> errorMessage(String errorMessage) {
        Assert.notNull(errorMessage, "errorMessage cannot be null.");
        this.errorMessage = errorMessage;
        return this;
    }

    public ValidationRuleBuilder<T> defaultMessage(String defaultMessage) {
        this.defaultMessage = defaultMessage;
        return this;
    }

    @Override
    public Rule<T> build() {
        super.otherwise(Action.builder().with((RuleContext ruleContext, RuleViolations ruleViolations) -> {
            if (getCondition() == null) return;

            ParameterMatch[] matches = ruleContext.match(getCondition().getDefinition());
            Object[] values = ruleContext.resolve(matches, getCondition().getDefinition());

            RuleViolationBuilder builder = RuleViolation.builder()
                    .with(getName())
                    .errorCode(errorCode)
                    .severity(severity)
                    .errorMessage(errorMessage)
                    .defaultMessage(defaultMessage);

            if (matches != null) {
                for (int i = 0; i < matches.length; i++) {
                    builder.param(matches[i].getDefinition().getName(), i < values.length ? values[i] : null);
                }
            }

            ruleViolations.add(builder.build(ruleContext.getMessageResolver(), ruleContext.getMessageFormatter(), ruleContext.getLocale()));
        })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                    .param(1)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build());

        return super.build();
    }
}
