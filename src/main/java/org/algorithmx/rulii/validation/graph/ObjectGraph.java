package org.algorithmx.rulii.validation.graph;

import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.reflect.ObjectFactory;
import org.algorithmx.rulii.validation.beans.AnnotatedBeanTypeDefinition;
import org.algorithmx.rulii.validation.beans.AnnotatedBeanTypeDefinitionFactory;
import org.algorithmx.rulii.validation.beans.FieldHolder;
import org.algorithmx.rulii.validation.beans.PropertyHolder;
import org.algorithmx.rulii.validation.beans.SourceHolder;
import org.algorithmx.rulii.validation.extract.AnnotatedTypeValueExtractor;
import org.algorithmx.rulii.validation.extract.ExtractedTypeValue;
import org.algorithmx.rulii.validation.extract.ExtractorRegistry;
import org.algorithmx.rulii.validation.types.AnnotatedTypeDefinition;

import java.beans.PropertyDescriptor;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.function.Predicate;

public class ObjectGraph {

    private Class<? extends Annotation> markerAnnotation;
    private Class<? extends Annotation> introspectionAnnotation;
    private Predicate<Class<?>> classFilter;
    private Predicate<Field> fieldFilter;
    private Predicate<PropertyDescriptor> propertyFilter;
    private Predicate<Method> methodFilter;
    private Comparator<Field> fieldComparator;
    private Comparator<PropertyDescriptor> propertyComparator;
    private Comparator<Method> methodComparator;

    private ExtractorRegistry extractorRegistry = ExtractorRegistry.create();
    private ObjectFactory objectFactory = ObjectFactory.create();

    private final Deque<GraphNode> candidates = new ArrayDeque<>();

    public ObjectGraph() {
        super();
    }

    public ObjectGraph(Class<? extends Annotation> markerAnnotation, Class<? extends Annotation> introspectionAnnotation) {
        super();
        Assert.notNull(markerAnnotation, "markerAnnotation cannot be null.");
        this.markerAnnotation = markerAnnotation;
        this.introspectionAnnotation = introspectionAnnotation;
    }

    public void traverse(GraphNode root, ObjectVisitor visitor) {
        Assert.notNull(visitor, "visitor cannot be null.");
        candidates.clear();

        if (!visitor.visitRoot(root)) return;

        try {
            // Add the root object(s)
            addCandidates(introspectCandidate(root, getExtractorRegistry(), getObjectFactory()), false);

            boolean flag = true;

            while (!candidates.isEmpty() && flag) {
                GraphNode candidate = candidates.remove();
                flag = visitor.visitCandidate(candidate);

                if (candidate.getTypeDefinition() != null && candidate.getTypeDefinition().isIntrospectionRequired()) {
                    addCandidates(introspectCandidate(candidate, getExtractorRegistry(), getObjectFactory()), true);
                }
            }
        } finally {
            visitor.traversalComplete();
        }
    }

    protected List<GraphNode> introspectCandidate(GraphNode candidate,
                                                     ExtractorRegistry extractorRegistry,
                                                     ObjectFactory objectFactory) {
        if (candidate.isNull()) return Collections.emptyList();

        if (candidate.getTypeDefinition() != null
                && !candidate.getTypeDefinition().isIntrospectionRequired()) return Collections.emptyList();

        if (!isValid(candidate.getTarget().getClass())) return Collections.emptyList();

        AnnotatedBeanTypeDefinition typeDefinition = AnnotatedBeanTypeDefinitionFactory.create(candidate.getTarget().getClass(),
                markerAnnotation, introspectionAnnotation);
        List<GraphNode> result = new ArrayList<>();

        result.addAll(findCandidates(typeDefinition.getFields(), candidate, extractorRegistry, objectFactory));
        result.addAll(findCandidates(typeDefinition.getProperties(), candidate, extractorRegistry, objectFactory));

        /*if (candidate.getTypeDefinition() != null) {
            AnnotatedTypeDefinition rootTypeDefinition = createRootAnnotatedTypeDefinition(candidate, true);
            GraphNode rootNode = rootCandidate(candidate, rootTypeDefinition);
            if (rootNode != null) result.add(rootNode);
        }*/

        return result;
    }

    protected List<GraphNode> findCandidates(SourceHolder[] fields,
                                                GraphNode candidate,
                                                ExtractorRegistry extractorRegistry,
                                                ObjectFactory objectFactory) {
        List<GraphNode> result = new ArrayList<>();

        for (SourceHolder holder : fields) {

            if (fieldFilter != null && holder instanceof FieldHolder) {
                if (!fieldFilter.test(((FieldHolder) holder).getSource())) continue;
            }

            if (propertyFilter != null && holder instanceof PropertyHolder) {
                if (!propertyFilter.test(((PropertyHolder) holder).getSource())) continue;
            }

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

            if (extractedValue.getDefinition() == null) continue;

            if (extractedValue.getDefinition().hasDeclaredRules()) {
                result.add(new GraphNode(extractedValue.getValue(), sourceHolder.copy(extractedValue.getDefinition())));
            }
        }

        return result;
    }

    public boolean isValid(Class<?> c) {
        return classFilter == null || classFilter.test(c);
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

    protected Deque<GraphNode> getCandidates() {
        return candidates;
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

    public Predicate<Field> getFieldFilter() {
        return fieldFilter;
    }

    public Predicate<PropertyDescriptor> getPropertyFilter() {
        return propertyFilter;
    }

    public Predicate<Method> getMethodFilter() {
        return methodFilter;
    }

    public Comparator<Field> getFieldComparator() {
        return fieldComparator;
    }

    public Comparator<PropertyDescriptor> getPropertyComparator() {
        return propertyComparator;
    }

    public Comparator<Method> getMethodComparator() {
        return methodComparator;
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

    public void setFieldFilter(Predicate<Field> fieldFilter) {
        this.fieldFilter = fieldFilter;
    }

    public void setPropertyFilter(Predicate<PropertyDescriptor> propertyFilter) {
        this.propertyFilter = propertyFilter;
    }

    public void setMethodFilter(Predicate<Method> methodFilter) {
        this.methodFilter = methodFilter;
    }

    public void setFieldComparator(Comparator<Field> fieldComparator) {
        this.fieldComparator = fieldComparator;
    }

    public void setPropertyComparator(Comparator<PropertyDescriptor> propertyComparator) {
        this.propertyComparator = propertyComparator;
    }

    public void setMethodComparator(Comparator<Method> methodComparator) {
        this.methodComparator = methodComparator;
    }
}
