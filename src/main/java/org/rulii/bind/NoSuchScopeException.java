package org.rulii.bind;

import org.rulii.model.UnrulyException;

/**
 * The NoSuchScopeException class represents an exception that is thrown when attempting to access a scope that does not exist.
 * It is a subclass of UnrulyException, which is a parent class for all Rule Runtime exceptions.
 *
 * The NoSuchScopeException class provides the following information:
 * - The requested scope
 *
 * @author Max Arulananthan
 * @since 1.0
 * @see UnrulyException
 * @see NamedScope
 */
public class NoSuchScopeException extends UnrulyException {

    private static final long serialVersionUID = 0L;

    private final NamedScope scope;

    public NoSuchScopeException(NamedScope scope) {
        super("Scope [" + scope + "] does not exist.");
        this.scope = scope;
    }

    public NamedScope getScope() {
        return scope;
    }
}
