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
import org.algorithmx.rulii.bind.BindingException;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.convert.Converter;
import org.algorithmx.rulii.convert.ConverterRegistry;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.model.MethodDefinition;
import org.algorithmx.rulii.core.model.ParameterDefinition;
import org.algorithmx.rulii.lib.apache.reflect.TypeUtils;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.TypeReference;
import org.algorithmx.rulii.util.reflect.ObjectFactory;
import org.algorithmx.rulii.util.reflect.ReflectionUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Default Parameter Resolver implementation.
 *
 * @author Max Arulananthan
 * @since 1.0
 * @see ParameterResolver
 */
public class DefaultParameterResolver implements ParameterResolver {

    private final boolean autoConvert;

    public DefaultParameterResolver() {
        this(true);
    }

    public DefaultParameterResolver(boolean autoConvert) {
        super();
        this.autoConvert = autoConvert;
    }

    @Override
    public ParameterMatch[] match(MethodDefinition definition, Bindings bindings,
                                              BindingMatchingStrategy matchingStrategy,
                                              ObjectFactory objectFactory) throws BindingException {
        if (definition == null) return new ParameterMatch[0];

        ParameterMatch[] result = new ParameterMatch[definition.getParameterDefinitions().length];
        int index = 0;

        for (ParameterDefinition parameterDefinition : definition.getParameterDefinitions()) {
            BindingMatchingStrategy matcher = matchingStrategy;

            result[index] = null;

            // See if the parameter is overriding the matching strategy to be used.
            if (parameterDefinition.isMatchSpecified()) {
                matcher = objectFactory.createBindingMatchingStrategy(parameterDefinition.getMatchUsing());
            }

            // Find all the matching bindings
            List<Binding<Object>> matches = matcher.match(bindings, parameterDefinition.getName(),
                    parameterDefinition.getUnderlyingType(), parameterDefinition.containsGenericInfo());
            int matchesCount = matches.size();

            if (matchesCount == 0) {
                result[index] = new ParameterMatch(parameterDefinition, null);
            } else if (matchesCount == 1) {
                Binding<Object> binding = matches.get(0);
                result[index] = new ParameterMatch(parameterDefinition, binding);
            } else {
                // More than one match found; let's see if there is a primary candidate
                Binding<Object> primaryBinding = null;

                for (Binding<Object> binding : matches) {
                    // Primary candidate found
                    if (binding.isPrimary()) {
                        primaryBinding = binding;
                        break;
                    }
                }

                if (primaryBinding != null) {
                    result[index] = new ParameterMatch(parameterDefinition, primaryBinding);
                } else {
                    // Too many matches found; cannot proceed.
                    throw new BindingException("Multiple Bindings found for ("+ parameterDefinition.getTypeAndName() + ") using ("
                            + matchingStrategy + ") Matches (" + getMatches(matches) + "). Perhaps specify a primary Binding? ",
                            definition, parameterDefinition, matchingStrategy, matches);
                }
            }

            index++;
        }

        return result;
    }

    @Override
    public Object[] resolve(ParameterMatch[] matches, MethodDefinition definition, Bindings bindings,
                            BindingMatchingStrategy matchingStrategy, ConverterRegistry registry,
                            ObjectFactory objectFactory) throws BindingException {
        if (matches == null) return new Object[0];

        Object[] result = new Object[matches.length];

        for (int i = 0; i < result.length; i++) {
            // Make sure matches are passed
            if (matches[i] == null) throw new UnrulyException("Invalid state. You cannot have a null match");
            // Strict checks that the binding exists; non-strict lets the consumer deal with the consequences.
            result[i] = getValue(matches[i], definition, matchingStrategy, registry, objectFactory);
        }

        return result;
    }

    /**
     * Get the match value.
     *
     * @param match binding match.
     * @param definition method definition.
     * @param matchingStrategy strategy used.
     * @param registry converter registry.
     * @param objectFactory object factory.
     * @return match value.
     */
    protected Object getValue(ParameterMatch match, MethodDefinition definition,
                              BindingMatchingStrategy matchingStrategy,
                              ConverterRegistry registry,
                              ObjectFactory objectFactory) {
        Assert.notNull(match, "match cannot be null.");
        Assert.notNull(definition, "definition cannot be null.");
        Assert.notNull(matchingStrategy, "matchingStrategy cannot be null.");
        Assert.notNull(registry, "registry cannot be null.");
        Assert.notNull(objectFactory, "objectFactory cannot be null.");

        // Binding was not found; use the default
        if (!match.isMatched()) {
            if (match.getDefinition().isOptionalType()) return Optional.empty();
            // Return the default value if one is provided
            return getDefaultValue(match, definition, matchingStrategy, registry, objectFactory);
        }

        // Looks like they want the Binding itself
        if (match.getDefinition().isBindingType()) {
            return match.getBinding();
        }

        // Looks like they want a Optional<Binding>
        if (match.getDefinition().isOptionalType() && ReflectionUtils.isBinding(match.getDefinition().getUnderlyingType())) {
            return Optional.of(match.getBinding());
        }

        Object result = match.getBinding().getValue();

        // Perhaps we need to convert value?
        if (result != null && isAutoConvert()) {
            result = autoConvert(result, match, registry);
        }

        return match.getDefinition().isOptionalType() ? Optional.of(result) : result;
    }

    /**
     * Convert the value if needed.
     *
     * @param result original value.
     * @param match match.
     * @param registry converter registry.
     * @return converted value.
     */
    protected Object autoConvert(Object result, ParameterMatch match, ConverterRegistry registry) {
        Assert.notNull(match, "match cannot be null.");
        Assert.notNull(registry, "registry cannot be null.");

        // We don't have a binding move on
        if (match.getBinding() == null) return result;
        // We don't have a definition move on
        if (match.getDefinition() == null) return result;

        if (!TypeUtils.isAssignable(match.getDefinition().getType(), match.getBinding().getType())) {
            // Find a converter to convert to desired type
            Converter converter = registry.find(match.getBinding().getType(), match.getDefinition().getType());
            // Found a converter, let's try and convert it
            if (converter != null) result = converter.convert(result, match.getDefinition().getType());
        }

        return result;
    }

    /**
     * Retrieves a default value for the given match.
     *
     * @param match parameter match.
     * @param definition method definition.
     * @param matchingStrategy strategy used.
     * @param registry converter registry.
     * @param objectFactory object factory.
     * @return default value.
     */
    protected Object getDefaultValue(ParameterMatch match, MethodDefinition definition,
                                     BindingMatchingStrategy matchingStrategy,
                                     ConverterRegistry registry,
                                     ObjectFactory objectFactory) {
        Assert.notNull(match, "match cannot be null.");
        Assert.notNull(definition, "definition cannot be null.");
        Assert.notNull(matchingStrategy, "matchingStrategy cannot be null.");
        Assert.notNull(registry, "registry cannot be null.");
        Assert.notNull(objectFactory, "objectFactory cannot be null.");

        if (match.getDefinition() == null) return null;

        // Default type value.
        Object result = ReflectionUtils.getDefaultValue(match.getDefinition().getType());

        // Looks like we have a default text
        if (match.getDefinition().getDefaultValueText() != null) {
            result = getValueFromDefaultText(match, definition, matchingStrategy, registry, objectFactory);
        }

        return result;
    }

    /**
     * Retrieves the default value from text.
     *
     * @param match parameter match.
     * @param definition method definition.
     * @param matchingStrategy strategy used.
     * @param registry converter registry.
     * @param objectFactory object factory.
     * @return default value.
     */
    protected Object getValueFromDefaultText(ParameterMatch match, MethodDefinition definition,
                                             BindingMatchingStrategy matchingStrategy,
                                             ConverterRegistry registry,
                                             ObjectFactory objectFactory) {
        Assert.notNull(match, "match cannot be null.");
        Assert.notNull(definition, "definition cannot be null.");
        Assert.notNull(matchingStrategy, "matchingStrategy cannot be null.");
        Assert.notNull(registry, "registry cannot be null.");
        Assert.notNull(objectFactory, "objectFactory cannot be null.");

        if (match.getDefinition().getDefaultValueText() == null) return null;

        Converter<String, ?> converter = registry.find(String.class, match.getDefinition().getType());

        if (converter == null) {
            throw new BindingException("Cannot find a converter that will convert default value ["
                    + match.getDefinition().getDefaultValueText() + "] to type ["
                    + match.getDefinition().getType() + "]. Add Converter to registry and try again.", definition, match.getDefinition(),
                    matchingStrategy, null);
        }

        return match.getDefinition().getDefaultValue(converter);
    }

    @Override
    public boolean isAutoConvert() {
        return autoConvert;
    }

    private String getMatches(List<Binding<Object>> matches) {
        if (matches == null || matches.size() == 0) return "";

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < matches.size(); i++) {
            result.append(matches.get(i).getTypeAndName());
            if (i < matches.size() - 1) result.append(", ");
        }

        return result.toString();
    }
}
