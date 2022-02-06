package org.algorithmx.rulii.core.rulestream;

import java.util.Objects;

public class RuleStreamResult<T> {

    private T value;
    private boolean valueSet = false;

    public RuleStreamResult() {
        super();
    }

    public RuleStreamResult(T value) {
        super();
        setValue(value);
    }

    public boolean isValueSet() {
        return valueSet;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
        this.valueSet = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RuleStreamResult<?> that = (RuleStreamResult<?>) o;
        return valueSet == that.valueSet && Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value, valueSet);
    }

    @Override
    public String toString() {
        return "RuleStreamResult{" +
                "value=" + value +
                ", valueSet=" + valueSet +
                '}';
    }
}
