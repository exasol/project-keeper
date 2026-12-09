package com.exasol.projectkeeper.shared.config.workflow;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.jparams.verifier.tostring.ToStringVerifier;

import nl.jqno.equalsverifier.EqualsVerifier;

class WorkflowStepTest {
    @Test
    void testEqualsContract() {
        EqualsVerifier.forClass(WorkflowStep.class)
                .withIgnoredFields("commentSource")
                .verify();
    }

    @Test
    void commentSourceDoesNotChangeValueEquality() {
        final WorkflowStep step = WorkflowStep.createStep(Map.of("id", "step-id"));
        final WorkflowStep sameValues = WorkflowStep.createStep(Map.of("id", "step-id"));
        final int originalHash = step.hashCode();
        step.withCommentSource(new Object());
        assertThat(step, equalTo(sameValues));
        assertThat(step.hashCode(), equalTo(originalHash));
        assertThat(step.hashCode(), equalTo(sameValues.hashCode()));
    }

    @Test
    void testToString() {
        ToStringVerifier.forClass(WorkflowStep.class).verify();
    }

    @Test
    void getId() {
        final WorkflowStep step = WorkflowStep.createStep(Map.of("id", "step-id"));
        assertThat(step.getId(), equalTo("step-id"));
    }

    @Test
    void getIdMissing() {
        final WorkflowStep step = WorkflowStep.createStep(Map.of());
        assertThat(step.getId(), nullValue());
    }

    @Test
    void getRawObject() {
        final Map<String, Object> raw = Map.of("id", "step-id");
        final WorkflowStep step = WorkflowStep.createStep(raw);
        assertThat(step.getRawStep(), sameInstance(raw));
    }
}
