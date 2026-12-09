package com.exasol.projectkeeper.config;

import java.util.List;

import org.snakeyaml.engine.v2.api.LoadSettings;
import org.snakeyaml.engine.v2.api.lowlevel.Compose;
import org.snakeyaml.engine.v2.nodes.*;

import com.exasol.projectkeeper.shared.config.ProjectKeeperConfig;
import com.exasol.projectkeeper.shared.config.workflow.CustomWorkflow;

/** Associates YAML comment nodes with their validated customization values. */
// [impl->dsn~customize-build-process.customization-comments~1]
final class WorkflowConfigComments {
    private WorkflowConfigComments() {
    }

    /** Associates each configured step with its comment-bearing YAML content node by list position. */
    static void attach(final ProjectKeeperConfig config, final String yaml) {
        final List<Node> workflows = findWorkflowNodes(parseYamlWithComments(yaml));
        final List<CustomWorkflow> models = config.getCiBuildConfig().getWorkflows();
        for (int i = 0; i < Math.min(workflows.size(), models.size()); i++) {
            final Node workflow = workflows.get(i);
            final CustomWorkflow model = models.get(i);
            final List<Node> steps = sequence(value(workflow, "stepCustomizations"));
            for (int j = 0; j < Math.min(steps.size(), model.getSteps().size()); j++) {
                model.getSteps().get(j).getStep().withCommentSource(tuple(steps.get(j), "content"));
            }
        }
    }

    private static Node parseYamlWithComments(final String yaml) {
        return new Compose(LoadSettings.builder().setParseComments(true).build())
                .composeString(yaml)
                .orElse(null);
    }

    private static List<Node> findWorkflowNodes(final Node root) {
        return sequence(value(value(root, "build"), "workflows"));
    }

    /** Finds the named mapping entry, or returns {@code null} if the node or entry is absent. */
    private static NodeTuple tuple(final Node node, final String name) {
        if (node instanceof final MappingNode mapping) {
            return mapping.getValue().stream()
                    .filter(entry -> entry.getKeyNode() instanceof final ScalarNode key && name.equals(key.getValue()))
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    /** Returns the value of the named mapping entry, or {@code null} if it is absent. */
    private static Node value(final Node node, final String name) {
        final NodeTuple result = tuple(node, name);
        return result == null ? null : result.getValueNode();
    }

    /** Returns the sequence items, or an empty list if the node is not a sequence. */
    private static List<Node> sequence(final Node node) {
        return node instanceof final SequenceNode sequence ? sequence.getValue() : List.of();
    }
}
