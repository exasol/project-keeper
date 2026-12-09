package com.exasol.projectkeeper.shared.config.workflow;

import java.util.*;

/**
 * A build step in a GitHub workflow.
 * <p>
 * The parser-specific comment source is mutable because it is attached after the validated step is created. It is
 * excluded from equality and hashing because it is metadata, not part of the step's values; attaching it must not
 * change the identity of an otherwise equivalent step.
 */
public final class WorkflowStep {

    private final Map<String, Object> rawStep;
    private Object commentSource;

    private WorkflowStep(final Map<String, Object> rawStep) {
        this.rawStep = Objects.requireNonNull(rawStep, "rawStep");
    }

    /**
     * Create a list of workflow steps from a list of raw steps parsed from a YAML file.
     *
     * @param setupSteps list of raw steps
     * @return list of workflow steps
     */
    public static List<WorkflowStep> createSteps(final List<Map<String, Object>> setupSteps) {
        return setupSteps.stream().map(WorkflowStep::createStep).toList();
    }

    /**
     * Create a workflow step from a raw step parsed from a YAML file.
     *
     * @param buildStep raw step
     * @return workflow step
     */
    public static WorkflowStep createStep(final Map<String, Object> buildStep) {
        return new WorkflowStep(buildStep);
    }

    /**
     * Attach a parser-specific comment source without changing the step values.
     *
     * @param source comment source
     * @return this step
     */
    public WorkflowStep withCommentSource(final Object source) {
        this.commentSource = source;
        return this;
    }

    /**
     * Get the parser-specific comment source or {@code null}.
     *
     * @return parser-specific comment source, or {@code null}
     */
    public Object getCommentSource() {
        return commentSource;
    }

    /**
     * Get the ID of the step or {@code null} if no ID is set.
     *
     * @return step ID
     */
    public String getId() {
        return (String) this.rawStep.get("id");
    }

    /**
     * Get the original raw content of the step.
     *
     * @return original raw content
     */
    public Map<String, Object> getRawStep() {
        return rawStep;
    }

    @Override
    public String toString() {
        return "WorkflowStep [rawStep=" + rawStep + ", commentSource=" + commentSource + "]";
    }

    @Override
    public int hashCode() {
        return Objects.hash(rawStep);
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final WorkflowStep other = (WorkflowStep) obj;
        return Objects.equals(rawStep, other.rawStep);
    }
}
