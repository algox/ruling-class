package org.rulii.validation;


import org.rulii.model.UnrulyException;

public class ValidationRuleException extends UnrulyException {

    public ValidationRuleException(String message) {
        super(message);
    }
}
