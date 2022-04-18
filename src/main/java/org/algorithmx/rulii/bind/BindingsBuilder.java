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
package org.algorithmx.rulii.bind;

/**
 * Bindings builder.
 *
 * @author Max Arulananthan
 * @since 1.0
 * @see Bindings
 */
public final class BindingsBuilder {

    private static final BindingsBuilder instance = new BindingsBuilder();

    private BindingsBuilder() {
        super();
    }

    public static BindingsBuilder getInstance() {
        return instance;
    }

    /**
     * Default Bindings.
     *
     * @return Default Bindings.
     */
    public Bindings standard() {
        return new DefaultBindings();
    }
    
    public Bindings standard(BindingDeclaration...params) {
        Bindings result = standard();
        if (params != null) result.bind(params);
        return result;
    }

    public ImmutableBindings immutable(Bindings bindings) {
        return bindings.asImmutableBindings();
    }

    public ScopedBindings scoped() {
        return new DefaultScopedBindings(ScopedBindings.ROOT_SCOPE);
    }

    public ScopedBindings scoped(String name) {
        return new DefaultScopedBindings(name);
    }

    public ScopedBindings scoped(String name, Bindings bindings) {
        return new DefaultScopedBindings(name, bindings);
    }

    public ImmutableScopedBindings immutable(ScopedBindings bindings) {
        return bindings.asImmutableBindings();
    }
}
