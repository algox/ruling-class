/*
 * This software is licensed under the Apache 2 license, quoted below.
 *
 * Copyright (c) 1999-2021, Algorithmx Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.rulii.ruleset;

import org.rulii.lib.spring.util.Assert;
import org.rulii.rule.RuleExecutionStatus;
import org.rulii.rule.RuleResult;

import java.util.*;
import java.util.function.Predicate;

public class RuleSetStatus implements Iterable<RuleResult> {

    private final List<RuleResult> status = new LinkedList<>();
    private boolean preConditionCheck = false;

    public RuleSetStatus() {
        super();
    }

    public void add(RuleResult result) {
        Assert.notNull(result, "result cannot be null.");
        status.add(result);
    }

    public RuleResult getLastResult() {
        int size = size();
        return size > 0 ? status.get(size - 1) : null;
    }

    public List<RuleResult> getRuleResult(String ruleName) {
        Assert.notNull(ruleName, "ruleName cannot be null.");
        return getRuleResults(r -> ruleName.equals(r.rule().getName()));
    }

    public List<RuleResult> getPassed() {
        return getRuleResults(RuleExecutionStatus.PASS);
    }

    public List<RuleResult> getPassedOrSkipped() {
        return getRuleResults(RuleExecutionStatus.PASS, RuleExecutionStatus.SKIPPED);
    }

    public List<RuleResult> getFailed() {
        return getRuleResults(RuleExecutionStatus.FAIL);
    }

    public List<RuleResult> getFailedOrSkipped() {
        return getRuleResults(RuleExecutionStatus.FAIL, RuleExecutionStatus.SKIPPED);
    }

    public List<RuleResult> getSkipped() {
        return getRuleResults(RuleExecutionStatus.SKIPPED);
    }

    public RuleResult get(int index) {
        return status.get(index);
    }

    public boolean isAllPass() {
        return isTrue(r -> r.status().isPass());
    }

    public boolean isAllPassOrSkip() {
        return isTrue(r -> r.status().isPass() || r.status().isSkipped());
    }

    public boolean isAnyPass() {
        return isTrue(r -> !r.status().isPass());
    }

    public boolean isAnySkip() {
        return isTrue(r -> !r.status().isSkipped());
    }

    public boolean isAllSkip() {
        return isTrue(r -> r.status().isSkipped());
    }

    public boolean isAllFail() {
        return isTrue(r -> r.status().isFail());
    }

    public boolean isAnyFail() {
        return isTrue(r -> !r.status().isFail());
    }

    public boolean isAllFailOrSkip() {
        return isTrue(r -> r.status().isFail() || r.status().isSkipped());
    }

    public boolean isTrue(RuleExecutionStatus...statuses) {
        Set<RuleExecutionStatus> values = statuses != null ? new HashSet<>(Arrays.asList(statuses)) : new HashSet<>();
        return isTrue(r -> values.contains(r));
    }

    public boolean isTrue(Predicate<RuleResult> predicate) {
        boolean result = true;

        for (RuleResult ruleResult : status) {
            if (!predicate.test(ruleResult)) {
                result = false;
                break;
            }
        }

        return result;
    }

    public List<RuleResult> getRuleResults(RuleExecutionStatus...statuses) {
        Set<RuleExecutionStatus> values = statuses != null ? new HashSet<>(Arrays.asList(statuses)) : new HashSet<>();
        return getRuleResults(r -> values.contains(r));
    }

    public List<RuleResult> getRuleResults(Predicate<RuleResult> predicate) {
        List<RuleResult> result = new ArrayList<>();

        for (RuleResult ruleResult : status) {
            if (predicate.test(ruleResult)) {
                result.add(ruleResult);
            }
        }

        return Collections.unmodifiableList(result);
    }

    @Override
    public Iterator<RuleResult> iterator() {
        return status.iterator();
    }

    public int size() {
        return status.size();
    }

    public boolean isPreConditionCheck() {
        return preConditionCheck;
    }

    void setPreConditionCheck(boolean preConditionCheck) {
        this.preConditionCheck = preConditionCheck;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("pre = " + preConditionCheck + "; ");
        int size = size();

        for (int i = 0; i < size; i++) {
            result.append(status.get(i).rule().getName()).append(":").append(status.get(i).status().name());
            if (i < size - 1) result.append(",");
        }

        return result.toString();
    }
}
