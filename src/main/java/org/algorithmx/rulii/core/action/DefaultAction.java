/*
 * This software is licensed under the Apache 2 license, quoted below.
 *
 * Copyright (c) 1999-2021, Algorithmx Inc.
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

package org.algorithmx.rulii.core.action;

import org.algorithmx.rulii.bind.match.ParameterMatch;
import org.algorithmx.rulii.core.Identifiable;
import org.algorithmx.rulii.core.Ordered;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.model.DefinitionAware;
import org.algorithmx.rulii.core.model.MethodDefinition;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.reflect.MethodExecutor;

/**
 * Default Action implementation.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class DefaultAction implements Action, Identifiable, DefinitionAware<MethodDefinition>, Ordered {

    private final MethodDefinition methodDefinition;
    private final MethodExecutor methodExecutor;
    private final Object target;
    private final String displayName;
    private final String description;

    /**
     * Ctor taking meta information and the target object.
     *
     * @param target action target.
     * @param displayName name of the action.
     * @param methodDefinition meta info.
     *
     */
    public DefaultAction(Object target, String displayName, MethodDefinition methodDefinition) {
        super();
        Assert.notNull(methodDefinition, "methodDefinition cannot be null.");
        this.methodDefinition = methodDefinition;
        this.target = target;
        this.displayName = displayName != null ? displayName : "action";
        this.description = methodDefinition.getDescription() != null
                ? methodDefinition.getDescription()
                : getName() + "(" + (methodDefinition.getMethodParameterSignature()) + ")";
        this.methodExecutor = MethodExecutor.create(methodDefinition.getMethod());
    }

    @Override
    public Void run(RuleContext context) throws UnrulyException {
        Assert.notNull(context, "context cannot be null.");

        ParameterMatch[] matches = context.match(getDefinition());
        Object[] values = context.resolve(matches, getDefinition());
        context.getEventProcessor().firePreEvent(this,  matches, values);
        run(values);
        context.getEventProcessor().firePostEvent(this,  null, matches, values);

        return null;
    }

    protected void run(Object... args) {
        // Execute the Action Method
        methodExecutor.execute(target, args);
    }

    @Override
    public final MethodDefinition getDefinition() {
        return methodDefinition;
    }

    @Override
    public final Object getTarget() {
        return target;
    }

    @Override
    public String getName() {
        return displayName;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public int getOrder() {
        return getDefinition().getOrder();
    }

    public String getDisplayName() {
        return displayName;
    }
}