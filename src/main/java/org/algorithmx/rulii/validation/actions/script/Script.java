package org.algorithmx.rulii.validation.actions.script;

import org.algorithmx.rulii.annotation.ValidationMarker;
import org.algorithmx.rulii.annotation.ValidationMarkerContainer;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.lib.spring.core.Ordered;
import org.algorithmx.rulii.validation.AnnotatedRunnableBuilder;
import org.algorithmx.rulii.validation.BindingSupplier;

import java.lang.annotation.Documented;
import java.lang.annotation.Inherited;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Target({FIELD, METHOD, ANNOTATION_TYPE, PARAMETER, TYPE, TYPE_USE})
@Retention(RUNTIME)
@Inherited
@Documented
@Repeatable(Script.ScriptList.class)
@ValidationMarker(Script.ScriptActionBuilder.class)
public @interface Script {

    String value();

    String language();

    int order() default Ordered.LOWEST_PRECEDENCE;

    class ScriptActionBuilder implements AnnotatedRunnableBuilder<Script> {

        public ScriptActionBuilder() {
            super();
        }

        @Override
        public Action build(Script script, BindingSupplier bindingSupplier) {
            return buildAction(new ScriptAction(script.value(), script.language()), script.order());
        }
    }

    @Target({FIELD, METHOD, ANNOTATION_TYPE, PARAMETER, TYPE, TYPE_USE})
    @Retention(RUNTIME)
    @Inherited @Documented
    @ValidationMarkerContainer(Script.class)
    @interface ScriptList {
        Script[] value();
    }
}
