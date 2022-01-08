package org.algorithmx.rulii.validation.actions.rules;

import org.algorithmx.rulii.annotation.ValidationMarker;
import org.algorithmx.rulii.annotation.ValidationMarkerContainer;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.lib.spring.core.Ordered;
import org.algorithmx.rulii.validation.AnnotatedRunnableBuilder;
import org.algorithmx.rulii.validation.BindingSupplier;

import java.lang.annotation.*;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Target({FIELD, METHOD, ANNOTATION_TYPE, PARAMETER, TYPE, TYPE_PARAMETER, TYPE_USE})
@Retention(RUNTIME)
@Inherited
@Documented
@Repeatable(Rules.RulesList.class)
@ValidationMarker(Rules.RulesActionBuilder.class)
public @interface Rules {

    String value();

    int order() default Ordered.LOWEST_PRECEDENCE;

    class RulesActionBuilder implements AnnotatedRunnableBuilder<Rules> {

        public RulesActionBuilder() {
            super();
        }

        @Override
        public Action build(Rules rules, BindingSupplier bindingSupplier) {
            return buildAction(new RulesAction(rules.value()), rules.order());
        }
    }

    @Target({FIELD, METHOD, ANNOTATION_TYPE, PARAMETER, TYPE, TYPE_USE})
    @Retention(RUNTIME)
    @Inherited @Documented
    @ValidationMarkerContainer(Rules.class)
    @interface RulesList {
        Rules[] value();
    }
}