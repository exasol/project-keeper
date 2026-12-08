package com.exasol.projectkeeper.config;

import java.util.*;

import org.snakeyaml.engine.v2.api.LoadSettings;
import org.snakeyaml.engine.v2.api.lowlevel.Compose;
import org.snakeyaml.engine.v2.nodes.*;

import com.exasol.projectkeeper.shared.config.ProjectKeeperConfig;
import com.exasol.projectkeeper.shared.config.workflow.*;

/** Associates YAML comment nodes with their validated customization values. */
// [impl->dsn~customize-build-process.customization-comments~1]
final class WorkflowConfigComments {
    private WorkflowConfigComments() { }

    static void attach(final ProjectKeeperConfig config, final String yaml) {
        final Node root = new Compose(LoadSettings.builder().setParseComments(true).build())
                .composeString(yaml).orElse(null);
        final List<Node> workflows = sequence(value(value(root, "build"), "workflows"));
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

    private static NodeTuple tuple(final Node node, final String name) {
        if (!(node instanceof MappingNode mapping)) {
            return null;
        }
        return mapping.getValue().stream().filter(entry -> entry.getKeyNode() instanceof ScalarNode key
                && name.equals(key.getValue())).findFirst().orElse(null);
    }

    private static Node value(final Node node, final String name) {
        final NodeTuple result = tuple(node, name);
        return result == null ? null : result.getValueNode();
    }

    private static List<Node> sequence(final Node node) {
        return node instanceof SequenceNode sequence ? sequence.getValue() : List.of();
    }
}
