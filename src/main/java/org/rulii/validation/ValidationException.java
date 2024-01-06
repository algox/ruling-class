package org.rulii.validation;

import org.rulii.model.UnrulyException;

public class ValidationException extends UnrulyException {

    private final RuleViolations violations;

    public ValidationException(RuleViolations violations) {
        super();
        this.violations = violations;
    }

    public RuleViolations getViolations() {
        return violations;
    }
}
