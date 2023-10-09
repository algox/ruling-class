package org.algorithmx.rulii.validation.rules.in;

import org.algorithmx.rulii.annotation.Description;
import org.algorithmx.rulii.annotation.Rule;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.validation.BindingSupplier;
import org.algorithmx.rulii.validation.BindingValidationRule;
import org.algorithmx.rulii.validation.RuleViolationBuilder;
import org.algorithmx.rulii.validation.Severity;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * Validation Rule to make sure the the value is in the given set.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
@Rule
@Description("Value must be in the given set.")
public class InValidationRule extends BindingValidationRule {

    public static List<Class<?>> SUPPORTED_TYPES    = Arrays.asList(Object.class);

    public static final String ERROR_CODE       = "rulii.validation.rules.InValidationRule.errorCode";
    public static final String DEFAULT_MESSAGE  = "Value must be in one of the given values {1}. Given {0}.";

    private final Set<?> values;

    public InValidationRule(String bindingName, Set<?> values) {
        this(bindingName, ERROR_CODE, Severity.ERROR, null, values);
    }

    public InValidationRule(String bindingName, String errorCode, Severity severity, String errorMessage, Set<?> values) {
        super(bindingName, errorCode, severity, errorMessage, DEFAULT_MESSAGE);
        Assert.notNull(values, "values cannot be null.");
        this.values = values;
    }

    public InValidationRule(BindingSupplier bindingSupplier, String errorCode, Severity severity, String errorMessage, Set<?> values) {
        super(bindingSupplier, errorCode, severity, errorMessage, DEFAULT_MESSAGE);
        Assert.notNull(values, "values cannot be null.");
        this.values = values;
    }

    @Override
    protected boolean isValid(RuleContext ruleContext, Object value) {
        return values.contains(value);
    }

    @Override
    protected void customizeViolation(RuleContext ruleContext, RuleViolationBuilder builder) {
        builder.param("values", values.toString());
    }

    @Override
    public List<Class<?>> getSupportedTypes() {
        return SUPPORTED_TYPES;
    }

    public Set<?> getValues() {
        return values;
    }

    @Override
    public String toString() {
        return "EndsWithValidationRule{"
                + "values=" + values.toString()
                + "}";
    }
}
