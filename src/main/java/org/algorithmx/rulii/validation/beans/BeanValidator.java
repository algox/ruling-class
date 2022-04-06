package org.algorithmx.rulii.validation.beans;

import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.validation.RuleViolations;

public interface BeanValidator {

    static BeanValidator create() {
        return new DefaultBeanValidator();
    }

    RuleViolations validate(RuleContext context, Object bean, SourceHolder source) throws BeanValidationException;
}
