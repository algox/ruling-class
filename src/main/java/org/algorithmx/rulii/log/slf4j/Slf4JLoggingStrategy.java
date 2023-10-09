package org.algorithmx.rulii.log.slf4j;

import org.algorithmx.rulii.log.Logger;
import org.algorithmx.rulii.log.LoggingStrategy;

public class Slf4JLoggingStrategy implements LoggingStrategy {

    public Slf4JLoggingStrategy() {
        super();
    }

    @Override
    public boolean detect() {
        return true;
    }

    @Override
    public String getName() {
        return "slf4j";
    }

    @Override
    public Logger createLogger(Class<?> loggingClass) {
        return new Slf4JLogger();
    }
}
