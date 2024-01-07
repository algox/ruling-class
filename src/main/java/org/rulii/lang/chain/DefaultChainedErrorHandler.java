/*
 * This software is licensed under the Apache 2 license, quoted below.
 *
 * Copyright (c) 1999-2023, Algorithmx Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.rulii.lang.chain;

import org.rulii.bind.NamedScope;
import org.rulii.context.RuleContext;
import org.rulii.lang.action.Action;
import org.rulii.lib.spring.util.Assert;
import org.rulii.model.UnrulyException;
import org.rulii.util.RuleUtils;

/**
 * Error handler for an Action.
 *
 * @author Max Arulananthan
 * @since 1.0
 * @see Action
 */
public class DefaultChainedErrorHandler implements ChainedErrorHandler {

    private final Class<? extends Throwable> type;
    private final String errorBindingName;
    private final Action errorHandler;

    public DefaultChainedErrorHandler(Class<? extends Throwable> type, String errorBindingName, Action errorHandler) {
        super();
        Assert.notNull(type, "type cannot be null.");
        RuleUtils.validateName(errorBindingName);
        Assert.notNull(errorHandler, "errorHandler cannot be null.");
        this.type = type;
        this.errorBindingName = errorBindingName;
        this.errorHandler = errorHandler;
    }

    public void handleError(Throwable e, RuleContext context) {
        Assert.notNull(context, "context cannot be null.");

        if (!canProcess(e.getClass())) {
            throw new UnrulyException("Invalid mapping. Cannot process [" + e.getClass() + "] can only handle [" + type + "]");
        }

        NamedScope scope = context.getBindings().addScope();
        scope.getBindings().bind(getErrorBindingName(), e);

        try {
            getErrorHandler().run(context);
        } finally {
            // Clean up scope
            context.getBindings().removeScope(scope);
        }
    }

    public boolean canProcess(Class<? extends Throwable> c) {
        return type.isAssignableFrom(c);
    }

    public Class<? extends Throwable> getType() {
        return type;
    }

    public String getErrorBindingName() {
        return errorBindingName;
    }

    public Action getErrorHandler() {
        return errorHandler;
    }

    @Override
    public String toString() {
        return "ActionErrorHandler{" +
                "type=" + type +
                ", errorHandler=" + errorHandler +
                ", errorBindingName='" + errorBindingName + '\'' +
                '}';
    }
}
