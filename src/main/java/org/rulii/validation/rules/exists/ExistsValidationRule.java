package org.rulii.validation.rules.exists;

import org.rulii.annotation.Description;
import org.rulii.annotation.Rule;
import org.rulii.context.RuleContext;
import org.rulii.validation.BindingSupplier;
import org.rulii.validation.BindingValidationRule;
import org.rulii.validation.Severity;
import org.rulii.validation.ValidationRuleException;

import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 * Validation Rule to make sure the file exists.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
@Rule
@Description("File must exist.")
public class ExistsValidationRule extends BindingValidationRule {

    public static List<Class<?>> SUPPORTED_TYPES    = Arrays.asList(File.class);

    public static final String ERROR_CODE       = "rulii.validation.rules.ExistsValidationRule.errorCode";
    public static final String DEFAULT_MESSAGE  = "File must exist.";

    public ExistsValidationRule(String bindingName) {
        this(bindingName, ERROR_CODE, Severity.ERROR, null);
    }

    public ExistsValidationRule(String bindingName, String errorCode, Severity severity, String errorMessage) {
        super(bindingName, errorCode, severity, errorMessage, DEFAULT_MESSAGE);
    }

    public ExistsValidationRule(BindingSupplier bindingSupplier, String errorCode, Severity severity,
                                String errorMessage) {
        super(bindingSupplier, errorCode, severity, errorMessage, DEFAULT_MESSAGE);
    }

    @Override
    protected boolean isValid(RuleContext ruleContext, Object value) {
        if (value == null) return true;

        if (!(value instanceof File)) {
            throw new ValidationRuleException("ExistsValidationRule only applies to a File."
                    + "Supplied Class [" + value.getClass() + "]");
        }

        return ((File) value).exists();
    }

    @Override
    public List<Class<?>> getSupportedTypes() {
        return SUPPORTED_TYPES;
    }

    @Override
    public String toString() {
        return "ExistsValidationRule";
    }
}
