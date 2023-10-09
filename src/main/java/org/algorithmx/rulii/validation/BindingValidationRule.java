package org.algorithmx.rulii.validation;

import org.algorithmx.rulii.annotation.Given;
import org.algorithmx.rulii.annotation.Otherwise;
import org.algorithmx.rulii.annotation.Param;
import org.algorithmx.rulii.annotation.PreCondition;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.lib.spring.util.Assert;

import java.util.List;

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
    public boolean checkType(@Param(matchUsing = MatchByTypeMatchingStrategy.class) RuleContext ruleContext) {
        Object value = getBindingValue(ruleContext);

        boolean result = value == null || isSupported(value.getClass());
        if (!result) {
            // TODO : Log warning
        }
        return result;
    }

    @Given
    public boolean isValid(@Param(matchUsing = MatchByTypeMatchingStrategy.class) RuleContext ruleContext) {
        return isValid(ruleContext, getBindingValue(ruleContext));
    }

    @Otherwise
    public void otherwise(@Param(matchUsing = MatchByTypeMatchingStrategy.class) RuleContext ruleContext,
                          @Param(matchUsing = MatchByTypeMatchingStrategy.class) RuleViolations ruleViolations) {
        Object value = getBindingValue(ruleContext);
        RuleViolationBuilder builder = createRuleViolationBuilder()
                .param(bindingSupplier.getName(ruleContext), value);

        String parentName = bindingSupplier.getParentName(ruleContext);
        if (parentName != null) builder.param("parent", parentName);

        customizeViolation(ruleContext, builder);
        ruleViolations.add(builder.build(ruleContext.getMessageResolver(), ruleContext.getMessageFormatter(), ruleContext.getLocale()));
    }

    protected abstract boolean isValid(RuleContext ruleContext, Object value);

    protected void customizeViolation(RuleContext ruleContext, RuleViolationBuilder builder) {}

    protected BindingSupplier getBindingSupplier() {
        return bindingSupplier;
    }

    protected Object getBindingValue(RuleContext ruleContext) {
        return bindingSupplier.getValue(ruleContext);
    }

    public abstract List<Class<?>> getSupportedTypes();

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
