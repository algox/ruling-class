package org.algorithmx.rulii.log;

public interface Logger {

    boolean isDebugEnabled();
    void debug(String message);

    void warn(String message);

    void info(String message);

    void error(String message);

    void error(String message, Throwable ex);
}
