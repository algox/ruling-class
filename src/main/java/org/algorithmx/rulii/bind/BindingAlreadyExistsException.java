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

import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.lib.spring.util.Assert;

/**
 * Thrown when you attempt to declare an already existing Binding.
 *
 * @author Max Arulananthan
 * @since 1.0
 *
 */
public class BindingAlreadyExistsException extends UnrulyException {

	private static final long serialVersionUID = 0L;

	private final Binding existingBinding;

	/**
	 * Ctor with the existing binding.
	 * 
	 * @param existingBinding existing binding.
	 */
	public BindingAlreadyExistsException(Binding existingBinding) {
		super(getMessage(existingBinding));
		this.existingBinding = existingBinding;
	}

	public Binding getExistingBinding() {
		return existingBinding;
	}

	protected static String getMessage(Binding binding) {
		Assert.notNull(binding, "binding cannot be null.");
		return String.format("Binding with name [%s] type [%s] value [%s] already exists.",
				binding.getName(), binding.getType().getTypeName(), binding.getTextValue());
	}
}
