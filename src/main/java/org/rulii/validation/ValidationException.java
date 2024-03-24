package org.rulii.validation;

import org.rulii.model.UnrulyException;

/**
 * This class represents an exception that occurs during validation.
 * It is a subclass of the UnrulyException class.
 *
 * The validation exception contains a collection of rule violations that caused the validation failure.
 * It provides methods to retrieve the rule violations and check for specific types of errors.
 *
 * @author Max Arulananthan
 * @since 1.0
 *
 */
public class ValidationException extends UnrulyException {

    private final RuleViolations violations;

    /**
     * This method creates a new instance of the ValidationException class with the given RuleViolations object.
     *
     * @param violations the RuleViolations object representing the collection of rule violations that caused the validation failure
     */
    public ValidationException(RuleViolations violations) {
        super();
        this.violations = violations;
    }

    /**
     * Returns the rule violations associated with this validation exception.
     *
     * @return an instance of the RuleViolations class representing the collection of rule violations that caused the validation failure
     */
    public RuleViolations getViolations() {
        return violations;
    }
}
