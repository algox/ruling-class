package org.algorithmx.rulii.core.action;

public interface ActionErrorHandler extends Action {

    Action getAction();

    Action getErrorHandler();
}
