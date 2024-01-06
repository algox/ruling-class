package org.rulii.lang.action;

import org.rulii.lib.spring.util.Assert;

/**
 * Represents a mapping between an exception type and an action error handler.
 *
 * <p>
 * An instance of this class associates an exception type with an {@link ActionErrorHandler}.
 * When an exception of the specified type is thrown during the execution of an action in a rule context,
 * the associated error handler is invoked to handle the error.
 * </p>
 *
 * <p>
 * Example:
 * </p>
 * <pre>
 *     ActionErrorHandler errorHandler = (error, context) -> {
 *         // handle the error
 *     };
 *
 *     ActionErrorMapping mapping = new ActionErrorMapping(MyCustomException.class, errorHandler);
 * </pre>
 *
 * @see ActionErrorHandler
 * @author Max Arulananthan
 * @since 1.0
 */
public final class ActionErrorMapping {

    private final Class<? extends Throwable> type;
    private final ActionErrorHandler errorHandler;

    public ActionErrorMapping(Class<? extends Throwable> type, ActionErrorHandler errorHandler) {
        super();
        Assert.notNull(type, "type cannot be null.");
        Assert.notNull(errorHandler, "errorHandler cannot be null.");
        this.type = type;
        this.errorHandler = errorHandler;
    }

    public boolean canProcess(Throwable e) {
        return e != null && type.isAssignableFrom(e.getClass());
    }

    public Class<? extends Throwable> getType() {
        return type;
    }

    public ActionErrorHandler getErrorHandler() {
        return errorHandler;
    }

    @Override
    public String toString() {
        return "ActionErrorMapping{" +
                "type=" + type +
                ", errorHandler=" + errorHandler +
                '}';
    }
}
