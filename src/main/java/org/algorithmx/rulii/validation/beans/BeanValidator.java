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
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.validation.RuleViolations;
import org.algorithmx.rulii.validation.graph.AbstractObjectVisitor;
import org.algorithmx.rulii.validation.graph.GraphNode;
import org.algorithmx.rulii.validation.graph.ObjectGraph;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class BeanValidator extends AbstractObjectVisitor {

    private static final BeanRuleFactory ruleFactory = new BeanRuleFactory();

    private RuleContext context;
    private RuleViolations violations;

    public BeanValidator() {
        super();
    }

    public RuleViolations validate(RuleContext context, Object bean, SourceHolder source) throws BeanValidationException {
        Assert.notNull(context, "context cannot be null.");
        Assert.notNull(source, "source cannot be null.");

        this.context = context;
        this.violations = new RuleViolations();

        Bindings rootBeanScope = createRootBeanScope(bean, violations);
        context.getBindings().addScope("rootBeanScope", rootBeanScope);
        GraphNode candidate = new GraphNode(bean, source);

        try {
            ObjectGraph graph = new ObjectGraph(ValidationMarker.class, Validate.class);
            graph.traverse(new GraphNode(bean, source), this);
        } catch (BeanValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new BeanValidationException(candidate, violations, "Error trying to validate [" + candidate + "]", e);
        } finally {
            context.getBindings().removeScope(rootBeanScope);
        }

        return violations;
    }

    @Override
    public boolean visitRoot(GraphNode rootNode) {
        //System.err.println("XXX Root [" + rootNode + "]");
        process(rootNode);
        return true;
    }

    @Override
    public boolean visitCandidate(GraphNode node) {
        //System.err.println("XXX Candidate [" + node + "]");
        process(node);
        return true;
    }

    @Override
    public void traversalComplete() {
        //System.err.println("XXX Done");
    }

    protected Collection<GraphNode> process(GraphNode node) {
        List<GraphNode> result = Collections.emptyList();
        RuleViolations violations = new RuleViolations();
        Bindings beanScope = null;

        try {
            beanScope = createBeanScope(node.getTarget());
            beanScope.bind("violations", violations);
            getContext().getBindings().addScope("beanScope", beanScope);
            getContext().getBindings().addScope("candidateScope", createNodeScope("$value", node.getTarget()));

            runRules(getContext(), ruleFactory.getRules(context.getObjectFactory(), node.getTypeDefinition()));
            decorateAndTransferViolations(violations, this.violations, node);

            if (isIntrospectionRequired(node)) {
                result = introspectCandidate(node, context.getExtractorRegistry(), context.getObjectFactory());
            }

        } catch (Exception e) {
            throw new BeanValidationException(node, violations, "Error trying to validate [" + node + "]", e);
        } finally {
            if (beanScope != null) context.getBindings().removeScope(beanScope);
        }

        return result;
    }

    protected boolean isIntrospectionRequired(GraphNode candidate) {
        return candidate.getSourceHolder().isIntrospectionRequired();
    }

    protected Bindings createRootBeanScope(Object bean, RuleViolations violations) {
        Bindings result = Bindings.create();

        result.bind("root", bean);
        result.bind("violations", violations);

        return result;
    }

    protected void runRules(RuleContext context, RuleSet rules) {
        Assert.notNull(context, "context cannot be null.");
        if (rules == null) return;

        try {
            rules.run(context);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected Bindings createBeanScope(Object bean) {
        Bindings result = Bindings.create();

        if (bean == null) return result;

        FieldBindingLoader fieldLoader = new FieldBindingLoader();
        fieldLoader.load(result, bean);

        Set<String> names = result.getNames();

        PropertyBindingLoader propertyLoader = new PropertyBindingLoader();
        propertyLoader.setIgnoreProperties(names);
        propertyLoader.load(result, bean);

        return result;
    }

    protected Bindings createNodeScope(String bindingName, Object bean) {
        Bindings result = Bindings.create();
        result.bind("$bindingName", bindingName);
        result.bind(bindingName, bean);
        return result;
    }

    protected void decorateAndTransferViolations(RuleViolations source, RuleViolations target, GraphNode candidate) {
        if (source != null && source.size() > 0) {
            Arrays.stream(source.getViolations())
                    .forEach(v -> {
                        v.param("field", candidate.getPath());
                        v.param("description", candidate.getTypeDefinition().getSignature());
                        target.add(v);
                    });
        }
    }

    protected RuleContext getContext() {
        return context;
    }

    protected RuleViolations getViolations() {
        return violations;
    }

}
