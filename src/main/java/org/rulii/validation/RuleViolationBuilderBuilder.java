package org.rulii.validation;

import org.rulii.lib.spring.util.Assert;

/**
 * The RuleViolationBuilderBuilder class is a singleton class used to build RuleViolationBuilder objects.
 * It provides methods to create instances of RuleViolationBuilder.
 * RuleViolationBuilder objects are used to build RuleViolation objects and set various attributes such as error code,
 * severity, error message, default message, and parameters.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public final class RuleViolationBuilderBuilder {

    private static final RuleViolationBuilderBuilder instance = new RuleViolationBuilderBuilder();

    private RuleViolationBuilderBuilder() {
        super();
    }

    /**
     * Returns an instance of RuleViolationBuilderBuilder.
     *
     * @return an instance of RuleViolationBuilderBuilder
     */
    public static RuleViolationBuilderBuilder getInstance() {
        return instance;
    }

    /**
     * Creates a new RuleViolationBuilder object with the specified rule name.
     *
     * @param ruleName The name of the rule.
     * @return A RuleViolationBuilder object.
     */
    public RuleViolationBuilder with(String ruleName) {
        return new RuleViolationBuilder(ruleName);
    }

    /**
     * Builds a RuleViolationBuilder object with the given ValidationRule.
     *
     * @param rule The ValidationRule to use for building the RuleViolationBuilder.
     * @return A RuleViolationBuilder object.
     * @throws IllegalArgumentException if the rule is null.
     */
    public RuleViolationBuilder with(ValidationRule rule) {
        Assert.notNull(rule, "rule cannot be null.");
        return new RuleViolationBuilder(rule.getName())
                .errorCode(rule.getErrorCode())
                .severity(rule.getSeverity())
                .errorMessage(rule.getErrorMessage())
                .defaultMessage(rule.getDefaultMessage());
    }
}
