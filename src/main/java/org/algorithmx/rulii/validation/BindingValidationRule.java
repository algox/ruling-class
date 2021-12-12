package org.algorithmx.rulii.validation;

import org.algorithmx.rulii.annotation.Given;
import org.algorithmx.rulii.annotation.Match;
import org.algorithmx.rulii.annotation.Otherwise;
import org.algorithmx.rulii.annotation.PreCondition;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.lib.spring.util.Assert;

import java.util.Arrays;

public abstract class BindingValidationRule extends ValidationRule {

    private final BindingSupplier bindingSupplier;

    public BindingValidationRule(String bindingName, String errorCode, Severity severity, String defaultMessage) {
        this(bindingName, errorCode, severity, null, defaultMessage);
    }

    public BindingValidationRule(String bindingName, String errorCode, Severity severity,
                                 String errorMessage, String defaultMessage) {
        this(new SimpleBindingSupplier(bindingName) , errorCode, severity, errorMessage, defaultMessage);
    }

    public BindingValidationRule(BindingSupplier bindingSupplier, String errorCode, Severity severity,
                                 String errorMessage, String defaultMessage) {
        super(errorCode, severity, errorMessage, defaultMessage);
        Assert.notNull(bindingSupplier, "bindingSupplier cannot be null.");
        this.bindingSupplier = bindingSupplier;
    }

    @PreCondition
    public boolean checkType(@Match(using = MatchByTypeMatchingStrategy.class) RuleContext context) {
        Object value = getBindingValue(context);

        boolean result = value == null || isSupported(value.getClass());
        if (!result) {
            System.err.println("XXX Rule [" + getClass().getSimpleName()
                    + "] Value [" + value.getClass() + "] [" + Arrays.toString(getSupportedTypes()) + "]");
        }// TODO : Log warning
        return result;
    }

    @Given
    public boolean isValid(@Match(using = MatchByTypeMatchingStrategy.class) RuleContext context) {
        return isValid(context, getBindingValue(context));
    }

    @Otherwise
    public void otherwise(@Match(using = MatchByTypeMatchingStrategy.class) RuleContext context,
                          @Match(using = MatchByTypeMatchingStrategy.class) RuleViolations violations) {
        Object value = getBindingValue(context);
        RuleViolationBuilder builder = createRuleViolationBuilder()
                .param(bindingSupplier.getName(context), value);

        String parentName = bindingSupplier.getParentName(context);
        if (parentName != null) builder.param("parent", parentName);

        customizeViolation(context, builder);
        violations.add(builder.build(context.getMessageResolver(), context.getMessageFormatter(), context.getLocale()));
    }

    protected abstract boolean isValid(RuleContext context, Object value);

    protected void customizeViolation(RuleContext context, RuleViolationBuilder builder) {}

    protected BindingSupplier getBindingSupplier() {
        return bindingSupplier;
    }

    protected Object getBindingValue(RuleContext context) {
        return bindingSupplier.getValue(context);
    }

    public abstract Class<?>[] getSupportedTypes();

    public boolean isSupported(Class<?> type) {
        boolean result = false;

        for (Class<?> c : getSupportedTypes()) {
            if (c.isAssignableFrom(type)) {
                result = true;
                break;
            }
        }

        return result;
    }
}
