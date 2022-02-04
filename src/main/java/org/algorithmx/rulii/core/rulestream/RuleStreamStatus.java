package org.algorithmx.rulii.core.rulestream;

public enum RuleStreamStatus {

    ACTIVE, IN_ACTIVE;

    public boolean isActive() {
        return this == ACTIVE;
    }
}
