package com.exasol.projectkeeper.validators.files;

import static java.util.Arrays.asList;

import java.util.List;

import com.exasol.projectkeeper.validators.GeneratedFileNotice;

/**
 * This class customizes a GitHub workflow by delegating to a list of {@link WorkflowCustomizer}s.
 */
class GitHubWorkflowCustomizer implements ContentCustomizingTemplate.ContentCustomizer {
    private static final String GENERATED_COMMENT = GeneratedFileNotice.YAML_COMMENT + "\n";
    private final GitHubWorkflowIO yaml;
    private final List<WorkflowCustomizer> customizer;

    GitHubWorkflowCustomizer(final WorkflowCustomizer... customizer) {
        this(GitHubWorkflowIO.create(), asList(customizer));
    }

    GitHubWorkflowCustomizer(final GitHubWorkflowIO yaml, final List<WorkflowCustomizer> customizer) {
        this.yaml = yaml;
        this.customizer = customizer;
    }

    @Override
    public String customizeContent(final String content) {
        final String normalizedContent = content.replace("\r\n", "\n");
        final GitHubWorkflow workflow = yaml.loadWorkflow(normalizedContent.startsWith(GENERATED_COMMENT)
                ? normalizedContent.substring(GENERATED_COMMENT.length())
                : normalizedContent);
        customizeWorkflow(workflow);
        return GENERATED_COMMENT + yaml.dumpWorkflow(workflow);
    }

    private void customizeWorkflow(final GitHubWorkflow workflow) {
        this.customizer.forEach(c -> c.applyCustomization(workflow));
    }
}
