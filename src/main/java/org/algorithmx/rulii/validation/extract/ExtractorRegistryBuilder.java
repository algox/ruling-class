/*
 * This software is licensed under the Apache 2 license, quoted below.
 *
 * Copyright (c) 1999-2021, Algorithmx Inc.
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
package org.algorithmx.rulii.validation.extract;

import org.algorithmx.rulii.lib.spring.util.Assert;

public final class ExtractorRegistryBuilder {

    private final ExtractorRegistry registry;

    private ExtractorRegistryBuilder(ExtractorRegistry registry) {
        super();
        Assert.notNull("registry", "registry cannot be null.");
        this.registry = registry;
    }

    public static ExtractorRegistryBuilder empty() {
        return new ExtractorRegistryBuilder(new DefaultExtractorRegistry(false));
    }

    public static ExtractorRegistryBuilder standard() {
        return new ExtractorRegistryBuilder(new DefaultExtractorRegistry(true));
    }

    public ExtractorRegistryBuilder extractor(TypedValueExtractor extractor) {
        registry.register(extractor);
        return this;
    }

    public ExtractorRegistry build() {
        return registry;
    }
}
