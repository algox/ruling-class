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
package org.algorithmx.rulii.lang.action;

import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.model.UnrulyException;

/**
 * Chained Actions. The second action will be executed if the first one fails.
 *
 * @author Max Arulananthan.
 * @since 1.0
 * @see Action
 */
public class ActionErrorHandler implements Action {

    private final Action action;
    private final Action errorHandler;
    private final String errorBindingName;

    public ActionErrorHandler(Action action, Action errorHandler, String errorBindingName) {
        super();
        Assert.notNull(action, "action cannot be null.");
        Assert.notNull(errorHandler, "errorHandler cannot be null.");
        Assert.hasText(errorBindingName, "errorBindingName cannot be null/empty.");
        this.action = action;
        this.errorHandler = errorHandler;
        this.errorBindingName = errorBindingName;
    }

    public Void run(RuleContext context) throws UnrulyException {
        try {
            action.run(context);
        } catch (Exception ex) {
            Bindings bindings = context.getBindings().addScope();
            bindings.bind(errorBindingName, ex);

            try {
                errorHandler.run(context);
            } finally {
                context.getBindings().removeScope(bindings);
            }
        }

        return null;
    }

    public Object getTarget() {
        return null;
    }

    public Action getAction() {
        return action;
    }

    public Action getErrorHandler() {
        return errorHandler;
    }

    @Override
    public String getName() {
        return "onError";
    }

    @Override
    public String getDescription() {
        return action.getDescription() + ".onError(" + errorHandler.getDescription() + ")";
    }
}
