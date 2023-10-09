package org.algorithmx.rulii.log;

import org.algorithmx.rulii.log.slf4j.Slf4JLogger;
import org.algorithmx.rulii.log.slf4j.Slf4JLoggingStrategy;

import java.util.LinkedList;
import java.util.List;

public final class LoggerFactory {

    private static List<LoggingStrategy> loggingStrategies = new LinkedList<>();

    static {
        loggingStrategies.add(new Slf4JLoggingStrategy());
        loggingStrategies.add(new NoOpLoggingStrategy());
        strategy = detectLoggingSystem();
    }

    private static final LoggingStrategy strategy;

    private LoggerFactory() {
        super();

    }

    private static LoggingStrategy detectLoggingSystem() {
        LoggingStrategy result = null;

        for (LoggingStrategy strategy : loggingStrategies) {
            if (strategy.detect()) {
                result = strategy;
                strategy
                        .createLogger(LoggerFactory.class)
                        .info("Detected [" + strategy.getName() + "] logging system.");
                break;
            }
        }

        return result;
    }

    public static Logger getLogger(Class<?> loggingClass) {
        return strategy.createLogger(loggingClass);
    }

    private static class NoOpLoggingStrategy implements LoggingStrategy {

        public NoOpLoggingStrategy() {
            super();
        }

        @Override
        public boolean detect() {
            return true;
        }

        @Override
        public String getName() {
            return "NoOp";
        }

        @Override
        public Logger createLogger(Class<?> loggingClass) {
            return new NoOpLogger();
        }
    }

    private static class NoOpLogger implements Logger {

        public NoOpLogger() {
            super();
        }

        @Override
        public boolean isDebugEnabled() {
            return false;
        }

        @Override
        public void debug(String message) {}

        @Override
        public void warn(String message) {}

        @Override
        public void info(String message) {}

        @Override
        public void error(String message) {}

        @Override
        public void error(String message, Throwable ex) {}
    }
}
