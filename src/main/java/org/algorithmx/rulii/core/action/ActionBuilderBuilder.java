package org.algorithmx.rulii.core.action;

import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.config.RuliiSystem;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.function.ExecutableBuilder;
import org.algorithmx.rulii.core.model.MethodDefinition;
import org.algorithmx.rulii.lib.spring.core.BridgeMethodResolver;
import org.algorithmx.rulii.lib.spring.core.annotation.AnnotationUtils;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.reflect.ObjectFactory;
import org.algorithmx.rulii.util.reflect.ReflectionUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.function.Predicate;

public final class ActionBuilderBuilder {

    private static final ActionBuilderBuilder instance = new ActionBuilderBuilder();

    private static final Predicate<Method> FILTER =
            m -> ReflectionUtils.isAnnotated(m, org.algorithmx.rulii.annotation.Action.class)
                    && Modifier.isPublic(m.getModifiers()) && !m.isBridge();

    private ActionBuilderBuilder() {
        super();
    }

    public static ActionBuilderBuilder getInstance() {
        return instance;
    }

    public Action build(String script) {
        return with((RuleContext context) -> {
            context.getScriptProcessor().evaluate(script, context.getBindings());
        })
                .param(0)
                .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
                .build();
    }

    private static ActionBuilder with(Object target, MethodDefinition definition) {
        return new ActionBuilder(target, definition);
    }

    public Action[] build(Class<?> clazz) {
        Assert.notNull(clazz, "clazz cannot be null.");
        ObjectFactory objectFactory = RuliiSystem.getInstance().getObjectFactory();
        return build(clazz, objectFactory);
    }

    public Action[] build(Class<?> clazz, ObjectFactory factory) {
        return build(factory.createAction(clazz));
    }

    public Action[] build(Object target) {
        return build(target, org.algorithmx.rulii.annotation.Action.class, null, null);
    }

    public Action[] build(Object target, Class<? extends Annotation> annotationClass, Integer min, Integer max) {
        Assert.notNull(target, "target cannot be null.");
        Assert.notNull(annotationClass, "annotationClass cannot be null.");

        Class<?> clazz = target.getClass();
        Method[] candidates = ReflectionUtils.getMethodsWithAnnotation(clazz, annotationClass);

        if (min != null && candidates.length < min) {
            throw new UnrulyException("Not enough Action method(s) on class [" + target.getClass()
                    + "]. There must be at least " + min + " methods (Annotated with @" + annotationClass.getSimpleName()
                    + "). Currently there are [" + candidates.length
                    + "] candidates [" + Arrays.toString(candidates) + "]");
        }

        if (max != null && candidates.length > max) {
            // Too many matches
            throw new UnrulyException(clazz.getSimpleName() + " class has too many "
                    + annotationClass.getSimpleName() + " action methods. " + "There can be at most " + max
                    + " methods (Annotated with @" + annotationClass.getSimpleName()
                    + "). Currently there are [" + candidates.length
                    + "] candidates [" + Arrays.toString(candidates) + "]");
        }

        for (Method candidate : candidates) {
            if (!(candidate.getReturnType().equals(void.class))) {
                throw new UnrulyException("Action" + annotationClass.getSimpleName() + " must return a void. "
                        + clazz.getSimpleName() + " method " + candidate
                        + "] returns a [" + candidate.getReturnType() + "]");
            }

        }

        Action[] result = new Action[candidates.length];

        for (int i = 0; i < candidates.length; i++) {
            String name = extractName(candidates[0]);
            Method candidate = BridgeMethodResolver.findBridgedMethod(candidates[0]);
            ActionBuilder builder = with(target, MethodDefinition.load(candidate));
            if (name != null) builder.name(name);
            result[i] = builder.build();
        }

        return result;
    }

    public ActionBuilder withAction(Object target) {
        Method[] candidates = ReflectionUtils.getMethods(target.getClass(), FILTER);

        if (candidates == null || candidates.length == 0) {
            throw new UnrulyException("Action method not found on class [" + target.getClass() + "]");
        }

        // Too many Actions declared
        if (candidates.length > 1) {
            throw new UnrulyException("Too many action methods found on class [" + target.getClass() + "]. Candidates ["
                    + Arrays.toString(candidates) + "]");
        }

        String name = extractName(candidates[0]);
        Method candidate = BridgeMethodResolver.findBridgedMethod(candidates[0]);
        ExecutableBuilder.MethodInfo methodInfo = ExecutableBuilder.load(target, candidate);

        if (!void.class.equals(methodInfo.getDefinition().getReturnType())) {
            throw new UnrulyException("Actions must return a void [" + methodInfo.getDefinition().getMethod() + "]");
        }

        ActionBuilder result = new ActionBuilder(methodInfo.getTarget(), methodInfo.getDefinition());

        if (name != null) result.name(name);

        return result;
    }

    /**
     * As the name suggestion, this create an Action that does nothing.
     *
     * @return do nothing action.
     */
    public Action emptyAction() {
        return with(() -> {}).build();
    }

    /**
     * Creates a new action builder with no arguments.
     *
     * @param action desired action.
     * @return new ActionBuilder with no arguments.
     */
    public ActionBuilder with(NoArgAction action) {
        return withAction(action);
    }

    /**
     * Creates a new action with no arguments.
     *
     * @param action desired action.
     * @return new action with no arguments.
     */
    public Action build(NoArgAction action) {
        return withAction(action).build();
    }

    /**
     * Creates a new action builder with one argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @return new ActionBuilder with one arguments.
     */
    public <A> ActionBuilder with(UnaryAction<A> action) {
        return withAction(action);
    }

    /**
     * Creates a new action with one argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @return new Action with one arguments.
     */
    public <A> Action build(UnaryAction<A> action) {
        return withAction(action).build();
    }

    /**
     * Creates a new action builder with two argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @return new ActionBuilder with two arguments.
     */
    public <A, B> ActionBuilder with(BiAction<A, B> action) {
        return withAction(action);
    }

    /**
     * Creates a new action with two argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @return new Action with two arguments.
     */
    public <A, B> Action build(BiAction<A, B> action) {
        return withAction(action).build();
    }

    /**
     * Creates a new action builder with three argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @return new ActionBuilder with three arguments.
     */
    public <A, B, C> ActionBuilder with(TriAction<A, B, C> action) {
        return withAction(action);
    }

    /**
     * Creates a new action with three argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @return new action with three arguments.
     */
    public <A, B, C> Action build(TriAction<A, B, C> action) {
        return withAction(action).build();
    }

    /**
     * Creates a new action builder with four argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @param <D> generic type of the fourth parameter.
     * @return new ActionBuilder with four arguments.
     */
    public <A, B, C, D> ActionBuilder with(QuadAction<A, B, C, D> action) {
        return withAction(action);
    }

    /**
     * Creates a new action with four argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @param <D> generic type of the fourth parameter.
     * @return new action with four arguments.
     */
    public <A, B, C, D> Action build(QuadAction<A, B, C, D> action) {
        return withAction(action).build();
    }

    /**
     * Creates a new action builder with five argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @param <D> generic type of the fourth parameter.
     * @param <E> generic type of the fifth parameter.
     * @return new ActionBuilder with five arguments.
     */
    public <A, B, C, D, E> ActionBuilder with(QuinAction<A, B, C, D, E> action) {
        return withAction(action);
    }

    /**
     * Creates a new action with five argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @param <D> generic type of the fourth parameter.
     * @param <E> generic type of the fifth parameter.
     * @return new action with five arguments.
     */
    public <A, B, C, D, E> Action build(QuinAction<A, B, C, D, E> action) {
        return withAction(action).build();
    }

    /**
     * Creates a new action builder with six argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @param <D> generic type of the fourth parameter.
     * @param <E> generic type of the fifth parameter.
     * @param <F> generic type of the sixth parameter.
     * @return new ActionBuilder with six arguments.
     */
    public <A, B, C, D, E, F> ActionBuilder with(SexAction<A, B, C, D, E, F> action) {
        return withAction(action);
    }

    /**
     * Creates a new action with six argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @param <D> generic type of the fourth parameter.
     * @param <E> generic type of the fifth parameter.
     * @param <F> generic type of the sixth parameter.
     * @return new action with six arguments.
     */
    public <A, B, C, D, E, F> Action build(SexAction<A, B, C, D, E, F> action) {
        return withAction(action).build();
    }

    /**
     * Creates a new action builder with seven argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @param <D> generic type of the fourth parameter.
     * @param <E> generic type of the fifth parameter.
     * @param <F> generic type of the sixth parameter.
     * @param <G> generic type of the seventh parameter.
     * @return new ActionBuilder with seven arguments.
     */
    public <A, B, C, D, E, F, G> ActionBuilder with(SeptAction<A, B, C, D, E, F, G> action) {
        return withAction(action);
    }

    /**
     * Creates a new action with seven argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @param <D> generic type of the fourth parameter.
     * @param <E> generic type of the fifth parameter.
     * @param <F> generic type of the sixth parameter.
     * @param <G> generic type of the seventh parameter.
     * @return new action with seven arguments.
     */
    public <A, B, C, D, E, F, G> Action build(SeptAction<A, B, C, D, E, F, G> action) {
        return withAction(action).build();
    }

    /**
     * Creates a new action builder with eight argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @param <D> generic type of the fourth parameter.
     * @param <E> generic type of the fifth parameter.
     * @param <F> generic type of the sixth parameter.
     * @param <G> generic type of the seventh parameter.
     * @param <H> generic type of the eighth parameter.
     * @return new ActionBuilder with eight arguments.
     */
    public <A, B, C, D, E, F, G, H> ActionBuilder with(OctAction<A, B, C, D, E, F, G, H> action) {
        return withAction(action);
    }

    /**
     * Creates a new action with eight argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @param <D> generic type of the fourth parameter.
     * @param <E> generic type of the fifth parameter.
     * @param <F> generic type of the sixth parameter.
     * @param <G> generic type of the seventh parameter.
     * @param <H> generic type of the eighth parameter.
     * @return new action with eight arguments.
     */
    public <A, B, C, D, E, F, G, H> Action build(OctAction<A, B, C, D, E, F, G, H> action) {
        return withAction(action).build();
    }

    /**
     * Creates a new action with nine argument.
     *
     * @param action action action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @param <D> generic type of the fourth parameter.
     * @param <E> generic type of the fifth parameter.
     * @param <F> generic type of the sixth parameter.
     * @param <G> generic type of the seventh parameter.
     * @param <H> generic type of the eighth parameter.
     * @param <I> generic type of the ninth parameter.
     * @return new ActionBuilder with nine arguments.
     */
    public <A, B, C, D, E, F, G, H, I> ActionBuilder with(NovAction<A, B, C, D, E, F, G, H, I> action) {
        return withAction(action);
    }

    /**
     * Creates a new action with nine argument.
     *
     * @param action action action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @param <D> generic type of the fourth parameter.
     * @param <E> generic type of the fifth parameter.
     * @param <F> generic type of the sixth parameter.
     * @param <G> generic type of the seventh parameter.
     * @param <H> generic type of the eighth parameter.
     * @param <I> generic type of the ninth parameter.
     * @return new action with nine arguments.
     */
    public <A, B, C, D, E, F, G, H, I> Action build(NovAction<A, B, C, D, E, F, G, H, I> action) {
        return withAction(action).build();
    }

    /**
     * Creates a new action builder with ten argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @param <D> generic type of the fourth parameter.
     * @param <E> generic type of the fifth parameter.
     * @param <F> generic type of the sixth parameter.
     * @param <G> generic type of the seventh parameter.
     * @param <H> generic type of the eighth parameter.
     * @param <I> generic type of the ninth parameter.
     * @param <J> generic type of the ninth parameter.
     * @return new ActionBuilder with ten arguments.
     */
    public <A, B, C, D, E, F, G, H, I, J> ActionBuilder with(DecAction<A, B, C, D, E, F, G, H, I, J> action) {
        return withAction(action);
    }

    /**
     * Creates a new action with ten argument.
     *
     * @param action desired action.
     * @param <A> generic type of the first parameter.
     * @param <B> generic type of the second parameter.
     * @param <C> generic type of the third parameter.
     * @param <D> generic type of the fourth parameter.
     * @param <E> generic type of the fifth parameter.
     * @param <F> generic type of the sixth parameter.
     * @param <G> generic type of the seventh parameter.
     * @param <H> generic type of the eighth parameter.
     * @param <I> generic type of the ninth parameter.
     * @param <J> generic type of the ninth parameter.
     * @return new action with ten arguments.
     */
    public <A, B, C, D, E, F, G, H, I, J> Action build(DecAction<A, B, C, D, E, F, G, H, I, J> action) {
        return withAction(action).build();
    }

    private static String extractName(Method method) {
        org.algorithmx.rulii.annotation.Action action = AnnotationUtils.getAnnotation(method, org.algorithmx.rulii.annotation.Action.class);

        if (action == null) return null;

        return org.algorithmx.rulii.annotation.Action.NOT_APPLICABLE.equals(action.name()) ? null : action.name();
    }
}
