package com.exasol.projectkeeper.validators.pom.plugin;

import java.util.Collection;
import java.util.Optional;

import org.w3c.dom.Node;

import com.exasol.projectkeeper.shared.config.ProjectKeeperModule;

/**
 * Validator for error-code-crawler-maven-plugin.
 */
public class ErrorCodeCrawlerPluginTemplateGenerator implements PluginTemplateGenerator {
    private static final String TEMPLATE = "maven_templates/error-code-crawler-maven-plugin.xml";

    /** Create a new instance */
    public ErrorCodeCrawlerPluginTemplateGenerator() {
        // Empty constructor required by javadoc
    }

    @Override
    public Optional<Node> generateTemplate(final Collection<ProjectKeeperModule> enabledModules) {
        return Optional.of(new PluginTemplateReader().readPluginTemplate(TEMPLATE));
    }
}
