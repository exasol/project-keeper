package com.exasol.projectkeeper.validators.files;

import static com.exasol.projectkeeper.validators.files.FileTemplate.Validation.REQUIRE_EXACT;
import static java.util.stream.Collectors.joining;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

import com.exasol.errorreporting.ExaError;
import com.exasol.projectkeeper.config.ProjectKeeperConfigReader;
import com.exasol.projectkeeper.shared.config.BuildOptions;
import com.exasol.projectkeeper.shared.config.ProjectKeeperModule;
import com.exasol.projectkeeper.shared.config.workflow.*;
import com.exasol.projectkeeper.sources.AnalyzedSource;

class CiBuildWorkflowGenerator {
    private static final String OSSINDEX_AUTH_ID = "ossindex";
    private static final String WORKFLOW_PATH = ".github/workflows/";
    private static final String CI_BUILD_WORKFLOW_NAME = "ci-build.yml";
    private static final String CI_BUILD_PATH_IN_PROJECT = WORKFLOW_PATH + CI_BUILD_WORKFLOW_NAME;
    private final BuildOptions buildOptions;
    private final List<String> javaVersions;
    private final Supplier<String> nextJavaVersion;
    private final Set<String> usedWorkflowNames = new HashSet<>();

    CiBuildWorkflowGenerator(final BuildOptions buildOptions, final List<String> javaVersions,
            final Supplier<String> nextJavaVersion) {
        this.buildOptions = Objects.requireNonNull(buildOptions, "buildOptions");
        this.javaVersions = Objects.requireNonNull(javaVersions, "javaVersions");
        this.nextJavaVersion = Objects.requireNonNull(nextJavaVersion, "nextJavaVersion");
    }

    FileTemplate createCiBuildWorkflow() {
        final CiTemplateType buildType = getCiBuildType();
        final String templateResource = "templates/" + WORKFLOW_PATH + buildType.templateName;
        final FileTemplateFromResource template = new FileTemplateFromResource(templateResource,
                CI_BUILD_PATH_IN_PROJECT, REQUIRE_EXACT);
        template.replacing("ciBuildRunnerOS", buildOptions.getRunnerOs());
        template.replacing("freeDiskSpace", String.valueOf(buildOptions.shouldFreeDiskSpace()));
        template.replacing("nextJavaVersion", nextJavaVersion.get());
        template.replacing("ossindexAuditScript", ossindexAuditScript());

        if (buildType == CiTemplateType.EXASOL_VERSION_MATRIX) {
            template.replacing("matrixExasolDbVersions",
                    buildOptions.getExasolDbVersions().stream().map(this::quote).collect(joining(", ")));
            template.replacing("defaultExasolDbVersion", quote(buildOptions.getExasolDbVersions().get(0)));
        }
        final String buildJobId = buildType.buildJobId;
        return createTemplate(template, CI_BUILD_WORKFLOW_NAME, buildJobId);
    }

    private FileTemplate createTemplate(final FileTemplateFromResource template, final String workflowName,
            final String buildJobId) {
        final Optional<CustomWorkflow> workflow = findWorkflow(workflowName);
        final List<StepCustomization> customizations = workflow.map(CustomWorkflow::getSteps)
                .orElseGet(Collections::emptyList);
        final List<CustomJob> jobCustomizations = workflow.map(CustomWorkflow::getJobs)
                .orElseGet(Collections::emptyList);
        final String environmentName = workflow.map(CustomWorkflow::getEnvironment).orElse(null);
        final List<String> jobsToRemove = workflow
                .map(CustomWorkflow::getRemovedJobs).orElseGet(Collections::emptyList);
        return new ContentCustomizingTemplate(template, new GitHubWorkflowCustomizer( //
                javaVersionCustomizer(),
                // [impl->dsn~customize-build-process.ci-build~0]
                new GitHubWorkflowStepCustomizer(workflowName, customizations),
                // [impl->dsn~customize-build-process.ci-build.environment~1]
                new GitHubWorkflowEnvironmentCustomizer(buildJobId, environmentName),
                // [impl->dsn~customize-build-process.job-permissions~0]
                new GitHubWorkflowJobPermissionsCustomizer(jobCustomizations),
                // [impl->dsn~customize-build-process.remove-job~0]
                new GitHubWorkflowRemoveJobCustomizer(jobsToRemove)));
    }

    private GitHubWorkflowJavaVersionCustomizer javaVersionCustomizer() {
        return new GitHubWorkflowJavaVersionCustomizer(javaVersions, nextJavaVersion);
    }

    private List<StepCustomization> findCustomizations(final String workflowName) {
        return findWorkflow(workflowName)
                .map(CustomWorkflow::getSteps)
                .orElseGet(Collections::emptyList);
    }

    private Optional<CustomWorkflow> findWorkflow(final String workflowName) {
        final Optional<CustomWorkflow> workflow = buildOptions.getWorkflow(workflowName);
        if (workflow.isPresent()) {
            usedWorkflowNames.add(workflowName);
        }
        return workflow;
    }

    void verifyAllWorkflowCustomizationsAreUsed() {
        final List<String> unusedWorkflowNames = buildOptions.getWorkflows().stream()
                .map(CustomWorkflow::getWorkflowName)
                .filter(workflowName -> !usedWorkflowNames.contains(workflowName))
                .toList();
        if (!unusedWorkflowNames.isEmpty()) {
            throw new IllegalArgumentException(ExaError.messageBuilder("E-PK-CORE-198")
                    .message("Workflow customizations {{workflow names}} in file {{config file name}} are not used.",
                            unusedWorkflowNames, ProjectKeeperConfigReader.CONFIG_FILE_NAME)
                    .mitigation("Remove the customizations or configure workflows generated by Project Keeper.")
                    .toString());
        }
    }

    private String quote(final String value) {
        return '"' + value + '"';
    }

    private CiTemplateType getCiBuildType() {
        if (!buildOptions.getExasolDbVersions().isEmpty()) {
            return CiTemplateType.EXASOL_VERSION_MATRIX;
        }
        return CiTemplateType.DEFAULT;
    }

    // [impl->dsn~release-workflow.deploy-maven-central~1]
    // [impl->dsn~customize-build-process.release~0]
    FileTemplate createReleaseWorkflow(final List<AnalyzedSource> sources) {
        final Consumer<FileTemplateFromResource> templateCustomizer = template -> template
                .replacing("mavenCentralDeployment", mavenCentralDeploymentRequired(sources) ? "true" : "false");
        return createCustomizedWorkflow("release.yml", templateCustomizer);
    }

    private boolean mavenCentralDeploymentRequired(final List<AnalyzedSource> sources) {
        return sources.stream() //
                .map(AnalyzedSource::getModules) //
                .filter(Objects::nonNull) //
                .flatMap(Set::stream) //
                .anyMatch(ProjectKeeperModule.MAVEN_CENTRAL::equals);
    }

    // [impl->dsn~customize-build-process.dependency-check~0]
    FileTemplate createDependenciesCheckWorkflow() {
        return createCustomizedWorkflow("dependencies_check.yml",
                template -> template.replacing("ossindexAuditScript", ossindexAuditScript()));
    }

    // [impl->dsn~ossindex-audit-success~1,dsn~ossindex-audit-failure~1]
    private String ossindexAuditScript() {
        return """
                audit_log=$(mktemp)
                trap 'rm -f "$audit_log"' EXIT
                set +e
                ./mvnw --batch-mode test-compile \\
                    org.sonatype.ossindex.maven:ossindex-maven-plugin:audit \\
                    org.sonatype.ossindex.maven:ossindex-maven-plugin:audit-aggregate \\
                    --no-transfer-progress \\
                    -Dossindex.authId=%s \\
                    -Dossindex.fail=true \\
                    -Dossindex.reportFile=$(pwd)/ossindex-report.json 2>&1 | tee "$audit_log"
                audit_status=("${PIPESTATUS[@]}")
                set -e
                if (( audit_status[0] != 0 )); then exit "${audit_status[0]}"; fi
                if (( audit_status[1] != 0 )); then exit "${audit_status[1]}"; fi
                if grep -F -e 'Failed to fetch component-reports' -e 'missing username and/or password' "$audit_log" > /dev/null; then
                  echo 'OSS Index audit did not complete successfully.' >&2
                  exit 1
                fi
                """
                .formatted(OSSINDEX_AUTH_ID)
                .stripTrailing()
                .replace("\n", "\n          ");
    }

    private FileTemplate createCustomizedWorkflow(final String workflowName) {
        return createCustomizedWorkflow(workflowName, template -> {
        });
    }

    private FileTemplate createCustomizedWorkflow(final String workflowName,
            final Consumer<FileTemplateFromResource> templateCustomizer) {
        final String templateResource = "templates/" + WORKFLOW_PATH + workflowName;
        return createCustomizedWorkflow(templateResource, workflowName, templateCustomizer);
    }

    private FileTemplate createCustomizedWorkflow(final String templateResource, final String workflowName,
            final Consumer<FileTemplateFromResource> templateCustomizer) {
        final String pathInProject = WORKFLOW_PATH + workflowName;
        final FileTemplateFromResource template = new FileTemplateFromResource(templateResource,
                pathInProject, REQUIRE_EXACT);
        templateCustomizer.accept(template);
        final List<StepCustomization> customizations = findCustomizations(workflowName);
        final List<String> jobstoRemove = findWorkflow(workflowName)
                .map(CustomWorkflow::getRemovedJobs).orElseGet(Collections::emptyList);
        return new ContentCustomizingTemplate(template, new GitHubWorkflowCustomizer(javaVersionCustomizer(),
                new GitHubWorkflowStepCustomizer(workflowName, customizations),
                // [impl->dsn~customize-build-process.remove-job~0]
                new GitHubWorkflowRemoveJobCustomizer(jobstoRemove)));
    }

    enum CiTemplateType {
        DEFAULT(CI_BUILD_WORKFLOW_NAME, "build-and-test"),
        EXASOL_VERSION_MATRIX("ci-build-db-version-matrix.yml", "matrix-build");

        private final String templateName;
        private final String buildJobId;

        private CiTemplateType(final String templateName, final String buildJobId) {
            this.templateName = templateName;
            this.buildJobId = buildJobId;
        }
    }

    // [impl -> dsn~customize-build-process.broken-links-checker~1]
    public FileTemplate createBrokenLinksCheckerWorkflow() {
        return createCustomizedWorkflow("broken_links_checker.yml");
    }

    // [impl -> dsn~customize-build-process.project-keeper-verify~1]
    public FileTemplate createProjectKeeperVerifyWorkflow(final boolean hasNpmModule) {
        return createCustomizedWorkflow("non_maven_templates/.github/workflows/project-keeper-verify.yml",
                "project-keeper-verify.yml",
                template -> template.replacing("installNode", String.valueOf(hasNpmModule)));
    }
}
