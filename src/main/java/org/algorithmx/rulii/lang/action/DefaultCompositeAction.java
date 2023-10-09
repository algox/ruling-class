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

import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.model.MethodDefinition;
import org.algorithmx.rulii.model.SourceDefinition;
import org.algorithmx.rulii.model.UnrulyException;
import org.algorithmx.rulii.util.reflect.ReflectionUtils;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

/**
 * Default implementation of a Composition Action.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class DefaultCompositeAction implements CompositeAction {

    private static final MethodDefinition definition = loadDefinition();

    private final Action mainAction;
    private final List<AndThenAction> thenActions;
    private final List<ActionErrorHandler> errorHandlers;

    public DefaultCompositeAction(Action mainAction, List<AndThenAction> thenActions,
                                  List<ActionErrorHandler> errorHandlers) {
        super();
        Assert.notNull(mainAction, "mainAction cannot be null.");
        Assert.isTrue(thenActions.size() > 0 || errorHandlers.size() > 0, "must either have thenActions or errorHandlers");
        this.mainAction = mainAction;
        this.thenActions = thenActions != null ? thenActions : Collections.emptyList();
        this.errorHandlers = errorHandlers != null ? errorHandlers : Collections.emptyList();
    }

    @Override
    public Void run(RuleContext context) throws UnrulyException {

        try {
            mainAction.run(context);

            for (AndThenAction thenAction : thenActions) {
                if (thenAction == null) continue;
                handleThenAction(thenAction, context);
            }
        } catch (Throwable e) {
            boolean handled = false;

            for (ActionErrorHandler errorHandler : errorHandlers) {
                if (errorHandler == null || !errorHandler.canProcess(e.getClass())) continue;
                handleError(e, errorHandler, context);
                handled = true;
                break;
            }

            if (!handled) throw e;
        }

        return null;
    }

    private static MethodDefinition loadDefinition() {
        Method m = ReflectionUtils.findRunMethodWithRuleContext(DefaultCompositeAction.class);
        if (m == null) throw new UnrulyException("Could not find run method");
        return MethodDefinition.load(m, false, SourceDefinition.build());
    }

    private void handleThenAction(AndThenAction action, RuleContext context) {
        Assert.notNull(action, "action cannot be null.");
        Boolean shouldRun = true;

        if (action.getCondition() != null) {
            shouldRun = action.getCondition().run(context);
        }

        if (shouldRun == true) {
            action.getAction().run(context);
        }
    }

    private void handleError(Throwable e, ActionErrorHandler errorHandler, RuleContext context) {

        if (!e.getClass().isAssignableFrom(errorHandler.getType())) {
            throw new UnrulyException(new IllegalArgumentException("Cannot process [" + e.getClass() + "]"));
        }

        Bindings bindings = context.getBindings().addScope();
        bindings.bind(errorHandler.getErrorBindingName(), e);

        try {
            errorHandler.getErrorHandler().run(context);
        } finally {
            context.getBindings().removeScope(bindings);
        }
    }

    @Override
    public Action getMainAction() {
        return mainAction;
    }

    @Override
    public Object getTarget() {
        return this;
    }

    @Override
    public String getName() {
        return "CompositeAction(" + mainAction.getName() + ")";
    }

    @Override
    public MethodDefinition getDefinition() {
        return definition;
    }

    @Override
    public String getDescription() {
        return "CompositeAction(" + mainAction.getDescription() + ")";
    }

    @Override
    public List<AndThenAction> getAndThenActions() {
        return thenActions;
    }

    @Override
    public List<ActionErrorHandler> getErrorHandlers() {
        return errorHandlers;
    }

    @Override
    public String toString() {
        return getDescription();
    }
}
