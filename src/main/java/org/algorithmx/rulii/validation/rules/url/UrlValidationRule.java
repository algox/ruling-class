package org.algorithmx.rulii.validation.rules.url;

import org.algorithmx.rulii.annotation.Description;
import org.algorithmx.rulii.annotation.Rule;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.lib.apache.validation.RegexValidator;
import org.algorithmx.rulii.lib.apache.validation.UrlValidator;
import org.algorithmx.rulii.validation.BindingSupplier;
import org.algorithmx.rulii.validation.BindingValidationRule;
import org.algorithmx.rulii.validation.Severity;
import org.algorithmx.rulii.validation.ValidationRuleException;

import java.util.Arrays;
import java.util.List;

/**
 * Validation Rule to make sure the the value must match a Url regex format.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
@Rule
@Description("Value must match a Url regex pattern.")
public class UrlValidationRule extends BindingValidationRule {

    public static List<Class<?>> SUPPORTED_TYPES    = Arrays.asList(CharSequence.class);

    public static final String ERROR_CODE       = "rulii.validation.rules.UrlValidationRule.errorCode";
    public static final String DEFAULT_MESSAGE  = "Value not a valid Url. Given {0}.";

    private String[] schemes;
    private String[] patterns;
    private UrlValidator validator;

    public UrlValidationRule(String bindingName, String[] schemes, String...patterns) {
        this(bindingName, ERROR_CODE, Severity.ERROR, null, schemes, patterns);
    }

    public UrlValidationRule(String bindingName, String errorCode, Severity severity, String errorMessage,
                             String[] schemes, String...patterns) {
        super(bindingName, errorCode, severity, errorMessage, DEFAULT_MESSAGE);
        this.schemes = schemes;
        this.patterns = patterns;
        this.validator = new UrlValidator(schemes, patterns != null ? new RegexValidator(patterns) : null, 0L);
    }

    public UrlValidationRule(BindingSupplier bindingSupplier, String errorCode, Severity severity,
                             String errorMessage, String[] schemes, String...patterns) {
        super(bindingSupplier, errorCode, severity, errorMessage, DEFAULT_MESSAGE);
        this.schemes = schemes;
        this.patterns = patterns;
        this.validator = new UrlValidator(schemes, patterns != null ? new RegexValidator(patterns) : null, 0L);
    }

    @Override
    protected boolean isValid(RuleContext ruleContext, Object value) {

        if (value == null) return true;

        if (!(value instanceof CharSequence))
            throw new ValidationRuleException("UrlValidationRule only applies to CharSequences(eg: Strings)."
                    + "Supplied Class [" + value.getClass() + "] value [" + value + "]");

        return validator.isValid(value.toString());
    }

    public String[] getSchemes() {
        return schemes;
    }

    public String[] getPatterns() {
        return patterns;
    }

    @Override
    public List<Class<?>> getSupportedTypes() {
        return SUPPORTED_TYPES;
    }

    @Override
    public String toString() {
        return "UrlValidationRule{" +
                "schemes=" + Arrays.toString(schemes) +
                ", patterns=" + Arrays.toString(patterns) +
                '}';
    }
}
