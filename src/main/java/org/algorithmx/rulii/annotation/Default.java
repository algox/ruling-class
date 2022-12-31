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
package org.algorithmx.rulii.annotation;

import org.algorithmx.rulii.convert.ConversionException;
import org.algorithmx.rulii.convert.Converter;

import java.lang.annotation.*;
import java.lang.reflect.Type;

/**
 * Provides a default value to an annotated method parameter. The textual value is converted using a
 * {@link org.algorithmx.rulii.convert.Converter}.
 *
 * @author Max Arulananthan
 * @since 1.0
 * @see org.algorithmx.rulii.convert.Converter
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(value={ElementType.PARAMETER})
@Documented
public @interface Default {

    /**
     * Default textual value.
     * @return default value.
     */
    String value();

    /**
     * Custom converter class.
     *
     * @return converter class.
     */
    Class<? extends Converter<? extends CharSequence, ?>> convertUsing() default DummyConverter.class;

    /**
     * Dummy Default Converter class.
     */
    class DummyConverter implements Converter<String, Object> {

        @Override
        public Type getSourceType() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Type getTargetType() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean canConvert(Type fromType, Type toType) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object convert(String value, Type toType) throws ConversionException {
            throw new UnsupportedOperationException();
        }
    }
}
