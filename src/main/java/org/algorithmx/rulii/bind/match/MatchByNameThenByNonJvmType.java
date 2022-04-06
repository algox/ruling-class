package org.algorithmx.rulii.bind.match;

import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.util.TypeReference;

import java.util.HashMap;
import java.util.Map;

public class MatchByNameThenByNonJvmType implements BindingMatchingStrategy {

    private final MatchByNameMatchingStrategy nameMatchingStrategy = new MatchByNameMatchingStrategy();
    private final MatchByTypeMatchingStrategy typeMatchingStrategy = new MatchByTypeMatchingStrategy();

    public MatchByNameThenByNonJvmType() {
        super();
    }

    @Override
    public <T> Map<String, Binding<T>> match(Bindings bindings, String name, TypeReference<T> type) {
        Map<String, Binding<T>> result = new HashMap<>();

        result.putAll(nameMatchingStrategy.match(bindings, name, type));
        if (result.size() > 0) return result;

        if (type.getType() instanceof Class) {
            Class<?> clazz = (Class<?>) type.getType();
            // Bootstrap classloader
            if (clazz.getClassLoader() == null) return result;
            if (clazz.getPackage() == null) return result;
            if (clazz.getPackage().getName().startsWith("java")) return result;
        }

        result.putAll(typeMatchingStrategy.match(bindings, name, type));

        return result;
    }
}
