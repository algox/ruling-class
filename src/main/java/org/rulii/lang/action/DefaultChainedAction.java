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
package org.rulii.lang.action;

import org.rulii.context.RuleContext;
import org.rulii.lib.spring.util.Assert;
import org.rulii.model.MethodDefinition;
import org.rulii.model.SourceDefinition;
import org.rulii.model.UnrulyException;
import org.rulii.util.reflect.ReflectionUtils;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Default implementation of a Chained Action.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class DefaultChainedAction implements ChainedAction {

    private static final MethodDefinition definition = loadDefinition();

    private final Action mainAction;
    private final List<NextActionMapping> thenActionMappings = new LinkedList<>();
    private final List<ActionErrorMapping> errorMappings = new LinkedList<>();

    public DefaultChainedAction(Action mainAction, List<NextActionMapping> thenActionMappings,
                                List<ActionErrorMapping> errorMappings) {
        super();
        Assert.notNull(mainAction, "mainAction cannot be null.");
        this.mainAction = mainAction;

        if (thenActionMappings != null) {
            this.thenActionMappings.addAll(thenActionMappings.stream()
                    .filter(Objects::nonNull).collect(Collectors.toList()));
        }

        if (errorMappings != null) {
            this.errorMappings.addAll(errorMappings.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList()));
        }
    }

    @Override
    public Void run(RuleContext context) throws UnrulyException {
        Assert.notNull(context, "context cannot be null.");

        try {
            mainAction.run(context);
        } catch (Throwable e) {
            boolean handled = false;

            // Run any matching error handlers
            for (ActionErrorMapping mapping : errorMappings) {
                if (mapping.canProcess(e)) {
                    mapping.getErrorHandler().handleError(e, context);
                    handled = true;
                    break;
                }
            }

            // Could not find a handler; re-throw the exception.
            if (!handled) throw e;
        }

        // Run any chained actions
        for (NextActionMapping actionMapping : thenActionMappings) {
            if (actionMapping.isApplicable(context)) {
                actionMapping.getAction().run(context);
            }
        }

        return null;
    }

    private static MethodDefinition loadDefinition() {
        Method m = ReflectionUtils.findRunMethodWithRuleContext(DefaultChainedAction.class);
        if (m == null) throw new UnrulyException("Could not find run method");
        return MethodDefinition.load(m, false, SourceDefinition.build());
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
    public List<NextActionMapping> getAndThenActionMappings() {
        return Collections.unmodifiableList(thenActionMappings);
    }

    @Override
    public List<ActionErrorMapping> getErrorMappings() {
        return Collections.unmodifiableList(errorMappings);
    }

    @Override
    public String toString() {
        return getDescription();
    }
}
