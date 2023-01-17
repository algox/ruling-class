package org.algorithmx.rulii.validation;

import org.algorithmx.rulii.model.UnrulyException;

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
