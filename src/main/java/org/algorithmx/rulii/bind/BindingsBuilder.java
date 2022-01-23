package org.algorithmx.rulii.bind;

public final class BindingsBuilder {

    private static final BindingsBuilder instance = new BindingsBuilder();

    private BindingsBuilder() {
        super();
    }

    public static BindingsBuilder getInstance() {
        return instance;
    }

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
