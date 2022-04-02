package org.algorithmx.rulii.validation.beans;

import org.algorithmx.rulii.annotation.ValidationMarker;
import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.rulestream.RuleStream;
import org.algorithmx.rulii.lib.spring.core.annotation.MergedAnnotations;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.RunnableComparator;
import org.algorithmx.rulii.util.reflect.ObjectFactory;
import org.algorithmx.rulii.validation.AnnotatedRunnableBuilder;
import org.algorithmx.rulii.validation.RuleContextBasedBindingSupplier;
import org.algorithmx.rulii.validation.types.AnnotatedTypeDefinition;
import org.algorithmx.rulii.validation.types.MarkedAnnotation;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultBeanRuleFactory implements BeanRuleFactory {

    private static final Map<AnnotatedElement, RuleStream> RULE_CACHE = new ConcurrentHashMap<>();

    public DefaultBeanRuleFactory() {
        super();
    }

    public RuleStream getRules(Class<?> clazz, ObjectFactory objectFactory) {
        Assert.notNull(clazz, "clazz cannot be null.");
        Assert.notNull(objectFactory, "objectFactory cannot be null.");
        return RULE_CACHE.computeIfAbsent(clazz, d -> createClassRules(clazz, objectFactory));
    }

    public RuleStream getRules(Method method, ObjectFactory objectFactory) {
        Assert.notNull(method, "method cannot be null.");
        Assert.notNull(objectFactory, "objectFactory cannot be null.");
        return RULE_CACHE.computeIfAbsent(method, d -> createMethodRules(method, objectFactory));
    }

    public RuleStream getRules(AnnotatedTypeDefinition definition, ObjectFactory objectFactory) {
        if (definition == null) return null;
        Assert.notNull(objectFactory, "objectFactory cannot be null.");
        return RULE_CACHE.computeIfAbsent(definition.getAnnotatedType(), d -> createAnnotatedTypeRules(definition, objectFactory));
    }

    protected RuleStream createClassRules(Class<?> clazz, ObjectFactory objectFactory) {
        MarkedAnnotation[] annotations = extractMarkedAnnotations(clazz.getAnnotations());
        return buildValidationRules(getClassRuleStreamName(clazz), clazz.getName(), objectFactory, annotations);
    }

    protected RuleStream createMethodRules(Method method, ObjectFactory objectFactory) {
        MarkedAnnotation[] annotations = extractMarkedAnnotations(method.getAnnotations());
        return buildValidationRules(getMethodRuleStreamName(method), method.toString(), objectFactory, annotations);
    }

    protected RuleStream createAnnotatedTypeRules(AnnotatedTypeDefinition definition, ObjectFactory objectFactory) {
        if (definition == null || !definition.hasDeclaredRules()) return null;
        return buildValidationRules(getAnnotatedTypeDefinitionStreamName(definition), definition.getSignature(),
                objectFactory, definition.getDeclaredRuleAnnotations());
    }

    protected MarkedAnnotation[] extractMarkedAnnotations(Class<?> annotatedType) {
        List<MarkedAnnotation> result = new ArrayList<>();

        MergedAnnotations.from(annotatedType.getAnnotations())
                .stream(ValidationMarker.class)
                .filter(a -> a != null)
                .forEach(a -> result.add(new MarkedAnnotation(a.synthesize(), a.getMetaSource() != null ? a.getMetaSource().synthesize() : null)));

        return result.toArray(new MarkedAnnotation[result.size()]);
    }

    protected MarkedAnnotation[] extractMarkedAnnotations(Annotation[] annotations) {
        List<MarkedAnnotation> result = new ArrayList<>();

        MergedAnnotations.from(annotations)
                .stream(ValidationMarker.class)
                .filter(a -> a != null)
                .forEach(a -> result.add(new MarkedAnnotation(a.synthesize(), a.getMetaSource() != null ? a.getMetaSource().synthesize() : null)));

        return result.toArray(new MarkedAnnotation[result.size()]);
    }

    private RuleStream buildValidationRules(String name, String description, ObjectFactory objectFactory, MarkedAnnotation[] markers) {
        if (markers == null || markers.length == 0) return null;

        List<Runnable> actions = new ArrayList<>();

        for (MarkedAnnotation marker : markers) {
            ValidationMarker validationRule = (ValidationMarker) marker.getMarker();

            if (validationRule == null) {
                // TODO : log it
                continue;
            }

            AnnotatedRunnableBuilder builder = objectFactory.create(validationRule.value(), true);
            Runnable runnable = builder.build(marker.getOwner(), new RuleContextBasedBindingSupplier());

            if (runnable != null) actions.add(runnable);
        }

        // Sort them in case order was specified
        Collections.sort(actions, new RunnableComparator());

        RuleStream result = RuleStream.builder()
                .with(name)
                .description(description)
                .run(actions)
                .build();

        return result;
    }

    protected String getClassRuleStreamName(Class<?> clazz) {
        return clazz.getSimpleName() + "_ValidationRules";
    }

    protected String getMethodRuleStreamName(Method method) {
        return method.getName() + "_ValidationRules";
    }

    protected String getAnnotatedTypeDefinitionStreamName(AnnotatedTypeDefinition definition) {
        return "anonymous_ValidationRules";
    }
}
