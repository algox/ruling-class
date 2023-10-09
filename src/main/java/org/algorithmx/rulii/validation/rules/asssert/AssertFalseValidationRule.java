package org.algorithmx.rulii.validation.rules.asssert;

import org.algorithmx.rulii.annotation.Description;
import org.algorithmx.rulii.annotation.Rule;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.validation.BindingSupplier;
import org.algorithmx.rulii.validation.BindingValidationRule;
import org.algorithmx.rulii.validation.Severity;
import org.algorithmx.rulii.validation.ValidationRuleException;

import java.util.Arrays;
import java.util.List;

/**
 * Validation Rule to make sure the value is false.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
@Rule
@Description("Value must be false.")
public class AssertFalseValidationRule extends BindingValidationRule {

    private static final List<Class<?>> SUPPORTED_TYPES = Arrays.asList(boolean.class, Boolean.class);

    public static final String ERROR_CODE       = "rulii.validation.rules.AssertFalseValidationRule.errorCode";
    public static final String DEFAULT_MESSAGE  = "Value must be false.";

    public AssertFalseValidationRule(String bindingName, String path) {
        this(bindingName, ERROR_CODE, Severity.ERROR, null);
    }

    public AssertFalseValidationRule(String bindingName, String errorCode,
                                     Severity severity, String errorMessage) {
        super(bindingName, errorCode, severity, errorMessage, DEFAULT_MESSAGE);
    }

    public AssertFalseValidationRule(BindingSupplier bindingSupplier, String errorCode,
                                     Severity severity, String errorMessage) {
        super(bindingSupplier, errorCode, severity, errorMessage, DEFAULT_MESSAGE);
    }

    @Override
    protected boolean isValid(RuleContext ruleContext, Object value) {
        if (value == null) return true;

        if (!(value instanceof Boolean)) {
            throw new ValidationRuleException("AssertFalseValidationRule only applies to a boolean."
                    + "Supplied Class [" + value.getClass() + "]");
        }

        return Boolean.FALSE.equals(value);
    }

    @Override
    public List<Class<?>> getSupportedTypes() {
        return SUPPORTED_TYPES;
    }

    @Override
    public String toString() {
        return "AssertFalseValidationRule";
    }
}
