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
package org.algorithmx.rulii.bind;

import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.log.Logger;
import org.algorithmx.rulii.log.LoggerFactory;
import org.algorithmx.rulii.util.RuleUtils;

import java.lang.reflect.Type;
import java.util.*;

/**
 * Default implementation of the Scoped Bindings.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class DefaultScopedBindings implements ScopedBindings {

    private static final Logger logger = LoggerFactory.getLogger(DefaultScopedBindings.class);

    private final Stack<NamedScope> scopes = new Stack<>();

    DefaultScopedBindings(String name) {
        this(name, Bindings.builder().standard());
    }

    DefaultScopedBindings(String name, Bindings bindings) {
        super();
        Assert.hasText(name, "name cannot be null/empty.");
        Assert.notNull(bindings, "bindings cannot be null.");
        this.scopes.push(new NamedScope(name, bindings));
    }

    @Override
    public Bindings addScope() {
        return addScope("anonymous-scope-" + UUID.randomUUID());
    }

    @Override
    public Bindings addScope(String name) {
        Assert.hasText(name, "name cannot be null/empty.");
        Bindings result = createBindings();
        addScope(name, result);
        return result;
    }

    @Override
    public void addScope(String name, Bindings bindings) {
        Assert.hasText(name, "name cannot be empty/null.");
        Assert.notNull(bindings, "bindings cannot be null.");
        Bindings existing = getScope(name);

        if (existing != null) {
            throw new BindingsAlreadyExistsException(name, existing);
        }

        scopes.push(new NamedScope(name, bindings));

        if (logger.isDebugEnabled()) {
            logger.debug("New Scope added [" + name + "]");
        }
    }

    @Override
    public Bindings getScope(String name) {
        Assert.hasText(name, "name cannot be empty/null.");
        Bindings result = null;

        for (NamedScope scope : scopes) {
            // Compare the reference to make sure we match.
            if (scope.name.equals(name)) {
                result = scope.bindings;
                break;
            }
        }

        return result;
    }

    @Override
    public String getScopeName(Bindings bindings) {
        Assert.notNull(bindings, "bindings cannot be null.");

        String result = null;

        for (NamedScope scope : scopes) {
            // Compare the reference to make sure we match.
            if (scope.bindings == bindings) {
                result = scope.name;
                break;
            }
        }

        return result;
    }

    @Override
    public Bindings removeScope() {
        // Check to make sure we are not removing the root scope
        if (scopes.size() == 1) {
            throw new CannotRemoveRootScopeException();
        }

        if (logger.isDebugEnabled()) {
            logger.debug("Scope removed [" + scopes.peek().getName() + "]");
        }

        return scopes.pop().bindings;
    }

    @Override
    public Bindings removeScope(String name) {
        Assert.hasText(name, "name cannot be empty/null.");
        Bindings bindings = getScope(name);

        // We couldn't find any such Scope.
        if (bindings == null) throw new NoSuchBindingsException(name);

        return removeScope(bindings);
    }

    @Override
    public Bindings removeScope(Bindings target) {
        Assert.notNull(target, "target cannot be null.");

        // Check to make sure we are not removing the root scope
        if (scopes.size() == 1) {
            throw new CannotRemoveRootScopeException();
        }

        boolean found = false;
        for (NamedScope scope : scopes) {
            // Compare the reference to make sure we match.
            if (scope.bindings == target) {
                found = true;
                break;
            }
        }

        // Could not find the requested Bindings
        if (!found) {
            throw new NoSuchBindingsException(target);
        }

        Bindings result;

        // We know the Scope exists;
        do {
            // Pop until we find our target
            result = removeScope();
        } while (result != target);

        return result;
    }

    @Override
    public <T> void bind(Binding<T> binding) {
        Assert.notNull(binding, "binding cannot be null.");
        List<Binding<T>> bindings = getAllBindings(binding.getName());

        for (Binding<T> b : bindings) {
            if (b.isFinal()) {
                throw new BindingAlreadyExistsException(b, binding, true);
            }
        }

        getCurrentScope().bind(binding);
    }

    @Override
    public Bindings getCurrentScope() {
        return scopes.peek().bindings;
    }

    @Override
    public Bindings getParentScope() {
        return getScopeSize() > 2 ? scopes.get(getScopeSize() - 2).bindings : null;
    }

    @Override
    public Bindings getRootScope() {
        return getScopeSize() > 0 ? scopes.get(0).bindings : null;
    }

    @Override
    public Bindings getGlobalScope() {
        return getScope(GLOBAL_SCOPE);
    }

    @Override
    public <T> Binding<T> getBinding(String name) {
        List<NamedScope> scopes = getScopes();

        if (scopes.size() == 0) return null;

        Binding<T> result = null;
        int size = scopes.size();
        // Must start at end and come up
        for (int i = size - 1; i >=0; i--) {
            result = scopes.get(i).bindings.getBinding(name);
            if (result != null) break;
        }

        return result;
    }

    @Override
    public <T> Binding<T> getBinding(String name, Type type) {
        List<NamedScope> scopes = getScopes();

        Binding<T> result = null;
        int size = scopes.size();
        // Must start at end and come up
        for (int i = size - 1; i >=0; i--) {
            result = scopes.get(i).bindings.getBinding(name, type);
            if (result != null) break;
        }

        return result;
    }

    @Override
    public <T> List<Binding<T>> getBindings(Type type) {
        List<Binding<T>> result = new LinkedList<>();
        List<NamedScope> scopes = getScopes();

        int size = scopes.size();
        // Must start at end and come up
        for (int i = size - 1; i >=0; i--) {
            result.addAll(scopes.get(i).bindings.getBindings(type));
            // Found something in this scope stop.
            if (result.size() > 0) break;
        }

        return result;
    }

    @Override
    public <T> List<Binding<T>> getAllBindings(Type type) {
        List<Binding<T>> result = new LinkedList<>();
        List<NamedScope> scopes = getScopes();

        // Must start at root and keep adding
        for (NamedScope scope : scopes) {
            result.addAll(scope.bindings.getBindings(type));
        }

        return result;
    }

    @Override
    public <T> List<Binding<T>> getAllBindings(String name) {
        List<Binding<T>> result = new LinkedList<>();
        List<NamedScope> scopes = getScopes();

        // Must start at root and keep adding
        for (NamedScope scope : scopes) {
            Binding<T> match = scope.bindings.getBinding(name);
            if (match != null) result.add(match);
        }

        return result;
    }

    @Override
    public int getScopeSize() {
        return scopes.size();
    }

    @Override
    public int size() {
        List<NamedScope> scopes = getScopes();
        int result = 0;

        for (NamedScope scope : scopes) {
            result += scope.bindings.size();
        }

        return result;
    }

    @Override
    public Map<String, ?> asMap() {
        List<NamedScope> scopes = getScopes();
        Map<String, Object> result = new HashMap<>();

        for (NamedScope scope : scopes) {
            result.putAll(scope.bindings.asMap());
        }

        return result;
    }

    @Override
    public Set<String> getNames() {
        return asMap().keySet();
    }

    /**
     * Iterator of all the Bindings starting with working scope and going up the Stack.
     *
     * @return all bindings (reverse order).
     */
    @Override
    public Iterator<Binding<?>> iterator() {
        List<NamedScope> scopes = getScopes();
        Set<Binding<?>> result = new HashSet<>();

        // Must start at root and keep adding
        for (NamedScope scope : scopes) {
            for (Iterator<Binding<?>> it = scope.bindings.iterator(); it.hasNext();) {
                result.add(it.next());
            }
        }

        return result.iterator();
    }

    /**
     * Creates a new scope.
     *
     * @return newly created Bindings.
     */
    protected Bindings createBindings() {
        return Bindings.builder().standard();
    }

    private List<NamedScope> getScopes() {
        return scopes;
    }

    @Override
    public String prettyPrint(String prefix) {
        StringBuilder result = new StringBuilder();
        int scopeIndex = 0;

        for (NamedScope scope : scopes) {
            result.append("Scope (index = " + (scopeIndex++) + ")");
            result.append(prefix + scope.bindings.prettyPrint(getTabs(scopeIndex + 1)));
            result.append(prefix + getTabs(scopeIndex));
        }

        return result.toString();
    }

    private String getTabs(int count) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < count; i++) {
            result.append(RuleUtils.TAB);
        }

        return result.toString();
    }

    @Override
    public String toString() {
        return prettyPrint("");
    }

    private static class NamedScope {
        private String name;
        private Bindings bindings;

        public NamedScope(String name, Bindings bindings) {
            Assert.notNull(name, "name cannot be null");
            Assert.notNull(bindings, "bindings cannot be null");
            this.name = name;
            this.bindings = bindings;
        }

        public String getName() {
            return name;
        }

        public Bindings getBindings() {
            return bindings;
        }

        @Override
        public String toString() {
            return "NamedScope{" +
                    "name='" + name + '\'' +
                    ", bindings=" + bindings +
                    '}';
        }
    }
}
