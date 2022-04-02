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
package org.algorithmx.rulii.validation.beans;

import org.algorithmx.rulii.annotation.Validate;
import org.algorithmx.rulii.annotation.ValidationMarker;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.bind.load.FieldBindingLoader;
import org.algorithmx.rulii.bind.load.PropertyBindingLoader;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.ruleset.RuleSet;
import org.algorithmx.rulii.core.rulestream.RuleStream;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.validation.RuleViolations;
import org.algorithmx.rulii.validation.graph.AbstractObjectVisitor;
import org.algorithmx.rulii.validation.graph.GraphNode;
import org.algorithmx.rulii.validation.graph.ObjectGraph;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class BeanValidator extends AbstractObjectVisitor {

    private static final String BINDING_NAME            = "$bindingName";
    private static final String VIOLATIONS_BINDING_NAME = "violations";
    private static final String VALUE_BINDING_NAME      = "$value";

    private final Map<Integer, Bindings> beanScopes = new HashMap<>();

    private BeanRuleFactory ruleFactory = new DefaultBeanRuleFactory();
    private WeakReference<RuleContext> context;
    private RuleViolations violations;

    public BeanValidator() {
        super();
    }

    public RuleViolations validate(RuleContext context, Object bean, SourceHolder source) throws BeanValidationException {
        Assert.notNull(context, "context cannot be null.");
        Assert.notNull(source, "source cannot be null.");

        this.context = new WeakReference<>(context);
        this.violations = new RuleViolations();
        this.beanScopes.clear();

        Bindings rootBeanScope = createRootBeanScope(bean, violations);
        context.getBindings().addScope("rootBeanScope", rootBeanScope);
        GraphNode candidate = new GraphNode(bean, source);
        RuleViolations result;

        try {
            ObjectGraph graph = new ObjectGraph(ValidationMarker.class, Validate.class);
            graph.traverse(new GraphNode(bean, source), this);
            result = violations.clone();
        } catch (BeanValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new BeanValidationException(candidate, violations, "Error trying to validate [" + candidate + "]", e);
        } finally {
            this.context = null;
            this.violations = null;
            this.beanScopes.clear();
            context.getBindings().removeScope(rootBeanScope);
        }

        return result;
    }

    @Override
    public boolean visitCandidateStart(GraphNode node) {

        if (node.getSourceHolder().isIntrospectionRequired()) {
            Bindings beanScope = createBeanScope(node.getTarget());
            getContext().getBindings().addScope("beanScope-" + System.identityHashCode(node.getTarget()), beanScope);
            beanScopes.put(node.getId(), beanScope);
            if (node.getTarget() != null) processClassRules(node, node.getTarget().getClass());
        }

        processRules(node);
        return true;
    }

    @Override
    public boolean visitCandidateEnd(GraphNode node) {
        Bindings beanScope = beanScopes.get(node.getId());
        if (beanScope != null) getContext().getBindings().removeScope(beanScope);
        return true;
    }

    protected void processClassRules(GraphNode node, Class<?> clazz) {
        RuleStream classRules = ruleFactory.getRules(clazz, getContext().getObjectFactory());

        if (classRules == null || classRules.isEmpty()) return;

        RuleViolations violations = new RuleViolations();

        try {
            runRules(getContext(), classRules);
            decorateAndTransferViolations(violations, this.violations, node);
        } catch (Exception e) {
            throw new BeanValidationException(node, violations, "Error trying to validate class [" + node + "]", e);
        }
    }

    protected void processRules(GraphNode node) {

        if (node.getTypeDefinition() == null || !node.getTypeDefinition().hasDeclaredRules()) return;

        RuleStream candidateRules = ruleFactory.getRules(node.getTypeDefinition(), getContext().getObjectFactory());

        if (candidateRules == null || candidateRules.isEmpty()) return;

        RuleViolations violations = new RuleViolations();
        Bindings candidateScope = null;

        try {
            candidateScope = createCandidateScope(VALUE_BINDING_NAME, node.getTarget(), violations);
            getContext().getBindings().addScope("candidateScope", candidateScope);
            runRules(getContext(), candidateRules);
            decorateAndTransferViolations(violations, this.violations, node);
        } catch (Exception e) {
            throw new BeanValidationException(node, violations, "Error trying to validate [" + node + "]", e);
        } finally {
            if (candidateScope != null) getContext().getBindings().removeScope(candidateScope);
        }
    }

    protected Bindings createRootBeanScope(Object bean, RuleViolations violations) {
        Bindings result = Bindings.builder().standard();

        result.bind("root", bean);
        result.bind(VIOLATIONS_BINDING_NAME, violations);

        return result;
    }

    protected void runRules(RuleContext context, RuleStream rules) {
        Assert.notNull(context, "context cannot be null.");
        if (rules == null) return;
        rules.run(context);
    }

    protected Bindings createBeanScope(Object bean) {
        Bindings result = Bindings.builder().standard();

        if (bean == null) return result;

        PropertyBindingLoader propertyLoader = new PropertyBindingLoader();
        propertyLoader.load(result, bean);

        FieldBindingLoader fieldLoader = new FieldBindingLoader();
        fieldLoader.setIgnoreFields(result.getNames());
        fieldLoader.load(result, bean);

        return result;
    }

    protected Bindings createCandidateScope(String bindingName, Object bean, RuleViolations violations) {
        Bindings result = Bindings.builder().standard();
        result.bind(BINDING_NAME, bindingName);
        result.bind(bindingName, bean);
        result.bind(VIOLATIONS_BINDING_NAME, violations);
        return result;
    }

    protected void decorateAndTransferViolations(RuleViolations source, RuleViolations target, GraphNode candidate) {
        if (source != null && source.size() > 0) {
            Arrays.stream(source.getViolations())
                    .forEach(v -> {
                        v.param("field", candidate.getPath());
                        if (candidate.getTypeDefinition() != null) v.param("description", candidate.getTypeDefinition().getSignature());
                        target.add(v);
                    });
        }
    }

    protected RuleContext getContext() {
        return context.get();
    }

    protected RuleViolations getViolations() {
        return violations;
    }

    public void setRuleFactory(BeanRuleFactory ruleFactory) {
        this.ruleFactory = ruleFactory;
    }
}
