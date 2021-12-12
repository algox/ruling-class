package org.algorithmx.rulii.validation.rules.positive;

import org.algorithmx.rulii.annotation.ValidationMarker;
import org.algorithmx.rulii.core.rule.Rule;
import org.algorithmx.rulii.lib.spring.core.Ordered;
import org.algorithmx.rulii.validation.AnnotatedRunnableBuilder;
import org.algorithmx.rulii.validation.BindingSupplier;
import org.algorithmx.rulii.validation.Severity;

import java.lang.annotation.Documented;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.CONSTRUCTOR;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.ElementType.TYPE_USE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Target({FIELD, METHOD, CONSTRUCTOR, ANNOTATION_TYPE, PARAMETER, TYPE_USE})
@Retention(RUNTIME)
@Inherited @Documented
@ValidationMarker(PositiveOrZero.PositiveOrZeroValidationRuleBuilder.class)
public @interface PositiveOrZero {

    String NOT_APPLICABLE = "N/A";

    String errorCode() default PositiveOrZeroValidationRule.ERROR_CODE;

    String message() default NOT_APPLICABLE;

    Severity severity() default Severity.ERROR;

    int order() default Ordered.LOWEST_PRECEDENCE;

    String when() default NOT_APPLICABLE;

    class PositiveOrZeroValidationRuleBuilder implements AnnotatedRunnableBuilder<PositiveOrZero> {

        public PositiveOrZeroValidationRuleBuilder() {
            super();
        }

        @Override
        public Rule build(PositiveOrZero positiveOrZero, BindingSupplier bindingSupplier) {
            PositiveOrZeroValidationRule rule = new PositiveOrZeroValidationRule(bindingSupplier,
                    positiveOrZero.errorCode(), positiveOrZero.severity(),
                    !NOT_APPLICABLE.equals(positiveOrZero.message()) ? positiveOrZero.message() : null);
            return buildRule(rule, positiveOrZero.order(), !NOT_APPLICABLE.equals(positiveOrZero.when()) ? positiveOrZero.when() : null);
        }
    }
}
