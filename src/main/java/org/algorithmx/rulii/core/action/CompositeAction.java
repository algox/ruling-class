package org.algorithmx.rulii.core.action;

public interface CompositeAction extends Action {

    Action getFirstAction();

    Action getSecondAction();
}
