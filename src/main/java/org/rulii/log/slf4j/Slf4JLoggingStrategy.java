package org.rulii.log.slf4j;

import org.rulii.log.LoggingStrategy;
import org.rulii.log.Logger;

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
