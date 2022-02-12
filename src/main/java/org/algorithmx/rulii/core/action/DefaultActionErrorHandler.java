package org.algorithmx.rulii.core.action;

import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.lib.spring.util.Assert;

public class DefaultActionErrorHandler implements ActionErrorHandler {

    private final Action action;
    private final Action errorHandler;

    public DefaultActionErrorHandler(Action action, Action errorHandler) {
        super();
        Assert.notNull(action, "action cannot be null.");
        Assert.notNull(errorHandler, "errorHandler cannot be null.");
        this.action = action;
        this.errorHandler = errorHandler;
    }

    @Override
    public Void run(RuleContext context) throws ActionExecutionException {
        try {
            action.run(context);
        } catch (Exception ex) {
            Bindings bindings = context.getBindings().addScope();
            bindings.bind("ex", ex);

            try {
                errorHandler.run(context);
            } finally {
                context.getBindings().removeScope(bindings);
            }
        }

        return null;
    }

    @Override
    public Object getTarget() {
        return null;
    }

    @Override
    public Action getAction() {
        return action;
    }

    @Override
    public Action getErrorHandler() {
        return errorHandler;
    }
}
