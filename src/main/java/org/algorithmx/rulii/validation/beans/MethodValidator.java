package org.algorithmx.rulii.validation.beans;

import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.validation.RuleViolations;

import java.lang.reflect.Method;

public interface MethodValidator {

    static MethodValidator create() {
        return new DefaultMethodValidator();
    }

    RuleViolations validateBefore(RuleContext context, Method method, Object...args) throws MethodValidationException;

    RuleViolations validateAfter(RuleContext context, Method method, Object resultValue, Object...args) throws MethodValidationException;
}
