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
package org.algorithmx.rulii.bind.match;

import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.util.TypeReference;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Default Matching Strategy which matches by name first and if no matches were found
 * then it will search by type (for classes that are not loaded by the primordial classloader)
 *
 * @author Max Arulananthan
 * @since 1.0
 * @see BindingMatchingStrategy
 */
public class MatchByNameThenByNonJvmType implements BindingMatchingStrategy {

    private final MatchByNameMatchingStrategy nameMatchingStrategy = new MatchByNameMatchingStrategy();
    private final MatchByTypeMatchingStrategy typeMatchingStrategy = new MatchByTypeMatchingStrategy();

    public MatchByNameThenByNonJvmType() {
        super();
    }

    @Override
    public <T> List<Binding<T>> match(Bindings bindings, String name, TypeReference<T> type) {
        List<Binding<T>> result = new LinkedList<>();

        result.addAll(nameMatchingStrategy.match(bindings, name, type));
        if (result.size() > 0) return result;

        if (type.getType() instanceof Class) {
            Class<?> clazz = (Class<?>) type.getType();
            // Bootstrap classloader
            if (clazz.getClassLoader() == null) return result;
            if (clazz.getPackage() == null) return result;
            if (clazz.getPackage().getName().startsWith("java")) return result;
        }

        result.addAll(typeMatchingStrategy.match(bindings, name, type));

        return result;
    }
}
