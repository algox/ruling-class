package org.rulii.registry;

import org.rulii.lang.Runnable;

/**
 * The MutableRegistry interface represents a registry that allows registration of Runnable objects.
 * 
 * @author Max Arulananthan
 * @since 1.0
 */
public interface MutableRegistry {

    /**
     * Registers a {@link org.rulii.lang.Runnable} runnable in the rule registry.
     *
     * @param runnable the runnable to register
     */
    void register(Runnable<?> runnable);
}
