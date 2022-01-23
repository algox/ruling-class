package org.algorithmx.rulii.validation;

import org.algorithmx.rulii.lib.spring.util.Assert;

public final class RuleViolationBuilderBuilder {

    private static final RuleViolationBuilderBuilder instance = new RuleViolationBuilderBuilder();

    private RuleViolationBuilderBuilder() {
        super();
    }

    public static RuleViolationBuilderBuilder getInstance() {
        return instance;
    }

    public RuleViolationBuilder with(String ruleName) {
        return new RuleViolationBuilder(ruleName);
    }

    public RuleViolationBuilder with(ValidationRule rule) {
        Assert.notNull(rule, "rule cannot be null.");
        RuleViolationBuilder result = new RuleViolationBuilder(rule.getName())
                .errorCode(rule.getErrorCode())
                .severity(rule.getSeverity())
                .errorMessage(rule.getErrorMessage())
                .defaultMessage(rule.getDefaultMessage());
        return result;
    }
}
