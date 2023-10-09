package org.algorithmx.rulii.log.slf4j;

import org.algorithmx.rulii.log.Logger;

public class Slf4JLogger implements Logger {

    public Slf4JLogger() {
        super();
    }

    @Override
    public boolean isDebugEnabled() {
        return true;
    }

    @Override
    public void debug(String message) {
        System.out.println(message);
    }

    @Override
    public void warn(String message) {
        System.out.println(message);
    }

    @Override
    public void info(String message) {
        System.out.println(message);
    }

    @Override
    public void error(String message) {
        System.err.println(message);
    }

    @Override
    public void error(String message, Throwable ex) {
        System.err.println(message);
        ex.printStackTrace();
    }
}
