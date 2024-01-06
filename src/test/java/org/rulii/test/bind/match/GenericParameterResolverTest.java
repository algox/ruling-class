package org.rulii.test.bind.match;

import org.rulii.bind.Binding;
import org.rulii.bind.Bindings;
import org.rulii.bind.ScopedBindings;
import org.rulii.bind.match.BindingMatchingStrategyType;
import org.rulii.bind.match.ParameterMatch;
import org.rulii.bind.match.ParameterResolver;
import org.rulii.convert.ConverterRegistry;
import org.rulii.lang.action.Action;
import org.rulii.model.MethodDefinition;
import org.rulii.util.reflect.ObjectFactory;
import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.List;

public class GenericParameterResolverTest<T extends CharSequence> {

    public GenericParameterResolverTest() {
        super();
    }

    @Test
    public void test1() {
        Action action = Action.builder()
                .with((Binding<BigDecimal> bind, T match) -> {}).build();

        ParameterResolver resolver = ParameterResolver.builder().build();
        MethodDefinition definition = action.getDefinition();

        ScopedBindings bindings = Bindings.builder().scoped();

        Binding<BigDecimal> var2 = bindings.bind(bind -> new BigDecimal("1000.01"));
        bindings.addScope();
        bindings.bind(a -> "genericMatch");

        List<ParameterMatch> matches = resolver.match(definition, bindings,
                BindingMatchingStrategyType.MATCH_BY_NAME_THEN_BY_TYPE.getStrategy(),
                ObjectFactory.builder().build());
        List<Object> values = resolver.resolve(matches, definition, bindings,
                BindingMatchingStrategyType.MATCH_BY_NAME_THEN_BY_TYPE.getStrategy(),
                ConverterRegistry.builder().build(), ObjectFactory.builder().build());

        Assert.assertEquals(var2, values.get(0));
        Assert.assertEquals("genericMatch", values.get(1));
    }
}
