package org.algorithmx.rulii.validation.rules.script;

import org.algorithmx.rulii.annotation.ValidationMarker;
import org.algorithmx.rulii.annotation.ValidationMarkerContainer;
import org.algorithmx.rulii.core.rule.Rule;
import org.algorithmx.rulii.lib.spring.core.Ordered;
import org.algorithmx.rulii.validation.AnnotatedRunnableBuilder;
import org.algorithmx.rulii.validation.BindingSupplier;
import org.algorithmx.rulii.validation.Severity;
import org.algorithmx.rulii.validation.rules.size.SizeValidationRule;

import java.lang.annotation.*;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Target({FIELD, METHOD, ANNOTATION_TYPE, PARAMETER, TYPE_USE})
@Retention(RUNTIME)
@Inherited
@Documented
@Repeatable(ScriptAssert.ScriptRuleList.class)
@ValidationMarker(ScriptAssert.ScriptRuleRuleBuilder.class)
public @interface ScriptAssert {

    String NOT_APPLICABLE = "N/A";

    String value();

    String language();

    String errorCode() default SizeValidationRule.ERROR_CODE;

    String message() default NOT_APPLICABLE;

    Severity severity() default Severity.ERROR;

    int order() default Ordered.LOWEST_PRECEDENCE;

    class ScriptRuleRuleBuilder implements AnnotatedRunnableBuilder<ScriptAssert> {

        public ScriptRuleRuleBuilder() {
            super();
        }

        @Override
        public Rule build(ScriptAssert scriptRule, BindingSupplier bindingSupplier) {
            ScriptAssertRule rule = new ScriptAssertRule(bindingSupplier, scriptRule.errorCode(), scriptRule.severity(),
                    !NOT_APPLICABLE.equals(scriptRule.message()) ? scriptRule.message() : null, scriptRule.value(), scriptRule.language());
            return buildRule(rule, scriptRule.order());
        }
    }

    @Target({FIELD, METHOD, ANNOTATION_TYPE, PARAMETER, TYPE_USE})
    @Retention(RUNTIME)
    @Inherited @Documented
    @ValidationMarkerContainer(ScriptAssert.class)
    @interface ScriptRuleList {
        ScriptAssert[] value();
    }
}
