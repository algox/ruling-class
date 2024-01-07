package org.rulii.lang.chain;

import org.rulii.lib.spring.util.Assert;

public final class ChainedErrorMapping {
    private final Class<? extends Throwable> type;
    private final ChainedErrorHandler errorHandler;

    public ChainedErrorMapping(Class<? extends Throwable> type, ChainedErrorHandler errorHandler) {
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

    public ChainedErrorHandler getErrorHandler() {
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
