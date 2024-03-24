package org.rulii.validation;


import org.rulii.model.UnrulyException;

/**
 * Exception class that represents a validation rule exception.
 * This exception is thrown when a validation rule is violated.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class ValidationRuleException extends UnrulyException {

    /**
     * Exception class that represents a validation rule exception.
     * This exception is thrown when a validation rule is violated.
     *
     * @param message The error message describing the validation rule violation
     */
    public ValidationRuleException(String message) {
        super(message);
    }
}
