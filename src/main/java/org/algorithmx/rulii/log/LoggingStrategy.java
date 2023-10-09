package org.algorithmx.rulii.log;

public interface LoggingStrategy {

    boolean detect();

    String getName();

    Logger createLogger(Class<?> loggingClass);
}
