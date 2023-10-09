package org.algorithmx.rulii.validation.rules.endswith;

import org.algorithmx.rulii.annotation.Description;
import org.algorithmx.rulii.annotation.Rule;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.validation.BindingSupplier;
import org.algorithmx.rulii.validation.BindingValidationRule;
import org.algorithmx.rulii.validation.RuleViolationBuilder;
import org.algorithmx.rulii.validation.Severity;
import org.algorithmx.rulii.validation.ValidationRuleException;

import java.util.Arrays;
import java.util.List;

/**
 * Validation Rule to make sure the the value must end with one of the given suffixes.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
@Rule
@Description("Value must end with one of the given suffixes.")
public class EndsWithValidationRule extends BindingValidationRule {

    public static List<Class<?>> SUPPORTED_TYPES    = Arrays.asList(CharSequence.class);

    public static final String ERROR_CODE       = "rulii.validation.rules.EndsWithValidationRule.errorCode";
    public static final String DEFAULT_MESSAGE  = "Value must end with one of the given suffixes {1}. Given {0}.";

    private final String[] suffixes;

    public EndsWithValidationRule(String bindingName, String...suffixes) {
        this(bindingName, ERROR_CODE, Severity.ERROR, null, suffixes);
    }

    public EndsWithValidationRule(String bindingName, String errorCode, Severity severity,
                                  String errorMessage, String...suffixes) {
        super(bindingName, errorCode, severity, errorMessage, DEFAULT_MESSAGE);
        Assert.notNull(suffixes, "suffixes cannot be null.");
        this.suffixes = suffixes;
    }

    public EndsWithValidationRule(BindingSupplier bindingSupplier, String errorCode, Severity severity,
                                         String errorMessage, String...suffixes) {
        super(bindingSupplier, errorCode, severity, errorMessage, DEFAULT_MESSAGE);
        Assert.notNull(suffixes, "suffixes cannot be null.");
        Assert.isTrue(suffixes.length > 0, "there must be at least one suffixes.");
        this.suffixes = suffixes;
    }

    @Override
    protected boolean isValid(RuleContext ruleContext, Object value) {

        if (value == null) return true;

        if (!(value instanceof CharSequence))
            throw new ValidationRuleException("EndsWithValidationRule only applies to CharSequences."
                    + "Supplied Class [" + value.getClass() + "] value [" + value + "]");

        boolean result = false;
        String stringValue = value.toString();

        for (String suffix : suffixes) {
            if (stringValue.endsWith(suffix)) {
                result = true;
                break;
            }
        }

        return result;
    }

    @Override
    protected void customizeViolation(RuleContext ruleContext, RuleViolationBuilder builder) {
        builder.param("suffixes", Arrays.toString(suffixes));
    }

    @Override
    public List<Class<?>> getSupportedTypes() {
        return SUPPORTED_TYPES;
    }

    public String[] getSuffixes() {
        return suffixes;
    }

    @Override
    public String toString() {
        return "EndsWithValidationRule{"
                + "suffixes=" + Arrays.toString(suffixes)
                + "}";
    }
}
