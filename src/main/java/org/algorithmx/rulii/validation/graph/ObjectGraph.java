/*
 * This software is licensed under the Apache 2 license, quoted below.
 *
 * Copyright (c) 1999-2022, Algorithmx Inc.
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

package org.algorithmx.rulii.validation.graph;

import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.reflect.ObjectFactory;
import org.algorithmx.rulii.validation.beans.AnnotatedBeanTypeDefinition;
import org.algorithmx.rulii.validation.beans.AnnotatedBeanTypeDefinitionFactory;
import org.algorithmx.rulii.validation.beans.SourceHolder;
import org.algorithmx.rulii.validation.extract.AnnotatedTypeValueExtractor;
import org.algorithmx.rulii.validation.extract.ExtractedTypeValue;
import org.algorithmx.rulii.validation.extract.ExtractorRegistry;
import org.algorithmx.rulii.validation.types.AnnotatedTypeDefinition;

import java.lang.annotation.Annotation;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;

public class ObjectGraph {

    private static final Predicate<Class<?>> STANDARD_CLASS_FILTER = c -> c.getClassLoader() != null
            && (c.getPackage() != null && !c.getPackage().getName().startsWith("java"))
            && !Objects.equals(Thread.class.getClassLoader(), c.getClassLoader());

    private final Class<? extends Annotation> markerAnnotation;
    private final Class<? extends Annotation> introspectionAnnotation;

    private final Deque<GraphNode> candidates = new ArrayDeque<>();
    private final Map<Object, GraphNode> introspectedCandidates = new IdentityHashMap();

    private Predicate<Class<?>> classFilter = STANDARD_CLASS_FILTER;
    private Predicate<SourceHolder> fieldFilter;
    private Comparator<SourceHolder> fieldComparator;

    private ExtractorRegistry extractorRegistry = ExtractorRegistry.builder().build();
    private ObjectFactory objectFactory = ObjectFactory.builder().build();

    public ObjectGraph(Class<? extends Annotation> markerAnnotation, Class<? extends Annotation> introspectionAnnotation) {
        super();
        Assert.notNull(markerAnnotation, "markerAnnotation cannot be null.");
        this.markerAnnotation = markerAnnotation;
        this.introspectionAnnotation = introspectionAnnotation;
    }

    public void traverse(GraphNode root, GraphContext context, ObjectVisitor visitor) {
        Assert.notNull(visitor, "visitor cannot be null.");
        candidates.clear();

        if (!visitor.visitRoot(root, context)) return;

        try {
            // Add the root object(s)
            addCandidate(root, true);

            boolean flag = true;

            while (!candidates.isEmpty() && flag) {
                GraphNode candidate = candidates.remove();

                if (candidate.isStartNode()) {
                    flag = visitor.visitCandidateStart(candidate, context);

                    if (flag && isIntrospectionRequired(candidate)) {
                        addCandidates(introspectCandidate(candidate, getExtractorRegistry(), getObjectFactory()), true);
                        introspected(candidate);
                    }
                } else if (candidate.isEndNode()) {
                    flag = visitor.visitCandidateEnd(candidate, context);
                }

            }
        } finally {
            visitor.traversalComplete(context);
            candidates.clear();
            introspectedCandidates.clear();
        }
    }

    protected List<GraphNode> introspectCandidate(GraphNode candidate,
                                                     ExtractorRegistry extractorRegistry,
                                                     ObjectFactory objectFactory) {
        // Target is null; nothing to introspect
        if (candidate.isNull()) return Collections.emptyList();
        // Looks like we have already introspected this object
        if (isIntrospected(candidate)) return Collections.emptyList();

        if (candidate.getTypeDefinition() != null
                && !candidate.getTypeDefinition().isIntrospectionRequired()) return Collections.emptyList();

        if (!isValid(candidate.getTarget().getClass())) return Collections.emptyList();

        AnnotatedBeanTypeDefinition typeDefinition = AnnotatedBeanTypeDefinitionFactory.get(candidate.getTarget().getClass(),
                getMarkerAnnotation(), getIntrospectionAnnotation());
        List<GraphNode> result = new ArrayList<>();

        result.addAll(findCandidates(typeDefinition.getFields(), candidate, extractorRegistry, objectFactory));
        result.addAll(findCandidates(typeDefinition.getProperties(), candidate, extractorRegistry, objectFactory));

        // End Traversal Node
        result.add(GraphNode.createEndNode(candidate));

        return result;
    }

    protected List<GraphNode> findCandidates(SourceHolder[] fields,
                                                GraphNode candidate,
                                                ExtractorRegistry extractorRegistry,
                                                ObjectFactory objectFactory) {
        List<GraphNode> result = new ArrayList<>();

        // Sort before proceeding
        if (getFieldComparator() != null) Arrays.sort(fields, getFieldComparator());

        for (SourceHolder holder : fields) {
            //// Filter out unwanted fields
            if (getFieldFilter() != null && !getFieldFilter().test(holder)) continue;

            List<GraphNode> candidates = extractCandidates(holder,
                    holder.getValue(candidate.getTarget()),
                    holder.getDefinition(),
                    extractorRegistry, objectFactory);

            candidates.stream()
                    .filter(c -> c != null && c.getTypeDefinition() != null)
                    .forEach(c -> {
                        c.setParent(candidate);
                        result.add(c);
                    });
        }

        return result;
    }

    protected List<GraphNode> extractCandidates(SourceHolder sourceHolder,
                                                Object target,
                                                AnnotatedTypeDefinition typeDefinition,
                                                ExtractorRegistry extractorRegistry,
                                                ObjectFactory objectFactory) {
        AnnotatedTypeValueExtractor valueExtractor = new AnnotatedTypeValueExtractor();
        List<ExtractedTypeValue> extractedValues = valueExtractor.extract(typeDefinition, target, extractorRegistry, objectFactory);
        List<GraphNode> result = new ArrayList<>();

        for (ExtractedTypeValue extractedValue : extractedValues) {
            // Skip
            if (extractedValue.getDefinition() == null) continue;
            // Add only if the node has Rules
            if (extractedValue.getDefinition().hasDeclaredRules() || extractedValue.getDefinition().isIntrospectionRequired()) {
                result.add(new GraphNode(extractedValue.getValue(), sourceHolder.copy(extractedValue.getDefinition())));
            }
        }

        return result;
    }

    public boolean isValid(Class<?> c) {
        return getClassFilter() == null || getClassFilter().test(c);
    }

    protected void addCandidates(List<GraphNode> candidates, boolean top) {
        if (candidates == null || candidates.size() == 0) return;

        if (top) Collections.reverse(candidates);

        candidates.stream()
                .filter(c -> c != null)
                .forEach(c -> addCandidate(c, top));
    }

    protected void addCandidate(GraphNode candidate, boolean top) {
        if (top) {
            getCandidates().addFirst(candidate);
        } else {
            getCandidates().add(candidate);
        }
    }

    private Deque<GraphNode> getCandidates() {
        return candidates;
    }

    protected boolean isIntrospectionRequired(GraphNode candidate) {
        return candidate.getSourceHolder().isIntrospectionRequired();
    }

    protected void introspected(GraphNode candidate) {
        if (candidate == null || candidate.getTarget() == null) return;
        introspectedCandidates.putIfAbsent(candidate.getTarget(), candidate);
    }

    protected boolean isIntrospected(GraphNode candidate) {
        if (candidate == null) return true;
        return introspectedCandidates.containsKey(candidate.getTarget());
    }

    public Class<? extends Annotation> getMarkerAnnotation() {
        return markerAnnotation;
    }

    public Class<? extends Annotation> getIntrospectionAnnotation() {
        return introspectionAnnotation;
    }

    public Predicate<Class<?>> getClassFilter() {
        return classFilter;
    }

    public Predicate<SourceHolder> getFieldFilter() {
        return fieldFilter;
    }

    public Comparator<SourceHolder> getFieldComparator() {
        return fieldComparator;
    }

    public ExtractorRegistry getExtractorRegistry() {
        return extractorRegistry;
    }

    public ObjectFactory getObjectFactory() {
        return objectFactory;
    }

    public void setClassFilter(Predicate<Class<?>> classFilter) {
        this.classFilter = classFilter;
    }

    public void setFieldFilter(Predicate<SourceHolder> fieldFilter) {
        this.fieldFilter = fieldFilter;
    }

    public void setFieldComparator(Comparator<SourceHolder> fieldComparator) {
        this.fieldComparator = fieldComparator;
    }

    public void setExtractorRegistry(ExtractorRegistry extractorRegistry) {
        this.extractorRegistry = extractorRegistry;
    }

    public void setObjectFactory(ObjectFactory objectFactory) {
        this.objectFactory = objectFactory;
    }
}
