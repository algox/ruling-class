package org.algorithmx.rulii.validation.rules.script;

import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.script.ScriptProcessor;
import org.algorithmx.rulii.validation.BindingSupplier;
import org.algorithmx.rulii.validation.BindingValidationRule;
import org.algorithmx.rulii.validation.Severity;

public class ScriptAssertRule extends BindingValidationRule {

    public static Class<?>[] SUPPORTED_TYPES    = {Object.class};

    public static final String ERROR_CODE       = "rulii.validation.rules.ScriptAssertRule.errorCode";
    public static final String DEFAULT_MESSAGE  = "Script Condition not met. Script {0}.";

    private final String scriptCondition;
    private final String language;

    public ScriptAssertRule(String bindingName, String scriptCondition, String language) {
        this(bindingName, ERROR_CODE, Severity.ERROR, null, scriptCondition, language);
    }

    public ScriptAssertRule(String bindingName, String errorCode, Severity severity,
                            String errorMessage, String scriptCondition, String language) {
        super(bindingName, errorCode, severity, errorMessage, DEFAULT_MESSAGE);
        Assert.notNull(scriptCondition, "scriptCondition cannot be null.");
        this.scriptCondition = scriptCondition;
        this.language = language;
    }

    public ScriptAssertRule(BindingSupplier bindingSupplier, String errorCode, Severity severity,
                            String errorMessage, String scriptCondition, String language) {
        super(bindingSupplier, errorCode, severity, errorMessage, DEFAULT_MESSAGE);
        Assert.notNull(scriptCondition, "scriptCondition cannot be null.");
        this.scriptCondition = scriptCondition;
        this.language = language;
    }

    @Override
    protected boolean isValid(RuleContext ruleContext, Object value) {
        return ScriptProcessor.builder()
                .with(language)
                .condition(scriptCondition)
                .run(ruleContext);
    }

    @Override
    public Object getBindingValue(RuleContext context) {
        return scriptCondition;
    }

    @Override
    public Class<?>[] getSupportedTypes() {
        return SUPPORTED_TYPES;
    }

    @Override
    public String toString() {
        return "ScriptRule{" +
                "scriptCondition='" + scriptCondition + '\'' +
                '}';
    }
}
