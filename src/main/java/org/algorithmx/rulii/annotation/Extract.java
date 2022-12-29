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
package org.algorithmx.rulii.annotation;

import org.algorithmx.rulii.validation.extract.TypedValueExtractor;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Annotation to mark a Type Value Extractor.
 *
 * @author Max Arulananthan
 * @since 1.0
 * @see TypedValueExtractor
 */
@Documented
@Target(value={ElementType.TYPE_USE, ElementType.TYPE_PARAMETER})
@Retention(RUNTIME)
public @interface Extract {

    /**
     * Type Value Extractor class.
     *
     * @return Type Value Extractor class.
     */
    Class<? extends TypedValueExtractor> using();
}
