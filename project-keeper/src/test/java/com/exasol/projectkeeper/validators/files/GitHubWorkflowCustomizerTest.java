package com.exasol.projectkeeper.validators.files;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.snakeyaml.engine.v2.nodes.MappingNode;

import com.exasol.projectkeeper.shared.config.workflow.WorkflowStep;

@ExtendWith(MockitoExtension.class)
class GitHubWorkflowCustomizerTest {

    @Mock
    WorkflowCustomizer customizerMock1;
    @Mock
    WorkflowCustomizer customizerMock2;

    @Test
    void startsWithGeneratedComment() {
        final String yaml = getCustomizedContent("""
                jobs:
                  build:
                    steps:
                """);
        assertThat(yaml, startsWith("# Generated and maintained by https://github.com/exasol/project-keeper\n"));
    }

    @Test
    void doesNotDuplicateGeneratedCommentWithWindowsLineEndings() {
        final String yaml = """
                # Generated and maintained by https://github.com/exasol/project-keeper
                jobs:
                  build:
                    steps:
                """;
        assertThat(getCustomizedContent(yaml.replace("\n", "\r\n")), equalTo(yaml));
    }

    @Test
    void noChangesWithEmptyCustomizerList() {
        assertThat(getCustomizedContent("""
                jobs:
                  build:
                    steps:
                """), equalTo("""
                # Generated and maintained by https://github.com/exasol/project-keeper
                jobs:
                  build:
                    steps:
                """));
    }

    @Test
    void noChangesWithNoOpCustomizer() {
        assertThat(getCustomizedContent("""
                jobs:
                  build:
                    steps:
                """, workflow -> {
        }), equalTo("""
                # Generated and maintained by https://github.com/exasol/project-keeper
                jobs:
                  build:
                    steps:
                """));
    }

    @Test
    void customizerUpdatesWorkflow() {
        assertThat(getCustomizedContent("""
                jobs:
                  build:
                    steps:
                      - id: step1
                """, workflow -> {
            workflow.getJob("build").insertStepAfter("step1", WorkflowStep.createStep(Map.of("id", "step2")));
        }), equalTo("""
                # Generated and maintained by https://github.com/exasol/project-keeper
                jobs:
                  build:
                    steps:
                      - id: step1
                      - {
                        id: step2
                      }
                """));
    }

    @Test
    // [utest->dsn~customize-build-process.preserve-comments~0]
    void preservesCommentsWhenReplacingStep() {
        final String customized = getCustomizedContent("""
                # workflow comment
                jobs:
                  build:
                    steps:
                      # explanation for the customized step
                      - id: step1 # inline comment
                """, workflow -> workflow.getJob("build").replaceStep("step1",
                WorkflowStep.createStep(Map.of("id", "step2"))));
        assertThat(customized,
                allOf(containsString("# workflow comment"),
                        containsString("# explanation for the customized step"), containsString("# inline comment"),
                        containsString("id: step2")));
    }

    @Test
    // [utest->dsn~customize-build-process.customization-comments~1]
    void preservesBothTemplateAndCustomizationComments() {
        final var parsed = (MappingNode) GitHubWorkflowIO.create().load("""
                content:
                  id: step2 # zizmor: ignore[unpinned-uses]
                """);
        final var source = parsed.getValue().get(0);
        final String result = getCustomizedContent("""
                jobs:
                  build:
                    steps:
                      - id: step1 # template comment
                """, workflow -> workflow.getJob("build").replaceStep("step1",
                WorkflowStep.createStep(Map.of("id", "step2")).withCommentSource(source)));
        assertThat(result, allOf(containsString("# template comment"),
                containsString("id: step2 # zizmor: ignore[unpinned-uses]")));
        GitHubWorkflowIO.create().loadWorkflow(result);
    }

    @Test
    void customizerCalledInOrder() {
        new GitHubWorkflowCustomizer(customizerMock1, customizerMock2).customizeContent("jobs: {}\n");
        final InOrder inOrder = inOrder(customizerMock1, customizerMock2);
        inOrder.verify(customizerMock1).applyCustomization(any());
        inOrder.verify(customizerMock2).applyCustomization(any());
        inOrder.verifyNoMoreInteractions();
    }

    private String getCustomizedContent(final String workflowTemplate,
            final WorkflowCustomizer... customizer) {
        return new GitHubWorkflowCustomizer(customizer).customizeContent(workflowTemplate);
    }
}
