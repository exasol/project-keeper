# System Requirement Specification for Project Keeper

## Introduction

Project Keeper (PK) is a tool that unifies the structure of repositories of the Exasol integration team.

## About This Document

### Goal

Goals of this plugin:

* Speed up repository creation
* Keep repository structure and common files up to date
* Unify repository structure

## Stakeholders

* Exasol Integration Team members

## Features

Features are the highest level requirements in this document that describe the main functionality of PK.

### Self Update

`feat~self-update~1`

PK can check if its own version equals the latest stable version of PK. If a newer stable version is available then PK performs a self-update.

Needs: dsn

### Verify Repository

`feat~verify-repo-setup~1`

PK can check if the repository structure is up to date.

Needs: req

#### Require Successful CI Dependencies

`req~ci-build-dependency-gate~1`

The generated Maven CI workflow's `build` job must run after its direct dependencies finish and succeed only if every job in `build.needs` succeeds. A failed, skipped, or cancelled dependency must cause `build` to fail.

Rationale:

GitHub normally skips a dependent job when a dependency fails or is skipped. Since `build` is used as a required merge check, it must report a failure rather than a skipped result when a dependency does not succeed.

Covers:

* `feat~verify-repo-setup~1`

Needs: dsn

#### Verify POM File

`req~verify-pom-file~1`

Needs: req

##### Verify Maven Plugins

`req~verify-mvn-plugins~1`

PK can verify that a project's pom.xml file contains commonly used plugins.

Covers:

* `req~verify-pom-file~1`

Needs: dsn

##### Verify Java Formatting

`req~maven-java-formatting~1`

PK configures Maven projects to verify Java source formatting during the build and provides a command to fix formatting. The build and IDE use the same formatter settings.

Rationale: Consistent formatting prevents unrelated reformatting changes in later pull requests.

Covers:

* `req~verify-pom-file~1`

Needs: dsn

##### Disable Telemetry

`req~disable-telemetry~1`

PK must disable telemetry to avoid polluting feature usage statistics when running tests locally or in CI.

Covers:

* `req~verify-pom-file~1`

Needs: dsn

##### Scan Dependencies for Vulnerabilities

`req~dependency-vulnerabilities~2`

PK must add a scanner to the Maven build that verifies that no dependency contains a vulnerability. The generated `dependencies_check.yml` workflow runs this scan weekly and fails when vulnerabilities are found. It does not create GitHub issues or pull requests, or send notifications.

Rationale:

The previous process created one GitHub issue per vulnerability and automatically opened dependency update pull requests. Some repositories accumulated more than 60 issues, making the issue tracker difficult to manage. Dependabot will monitor vulnerabilities; the scheduled check remains as a failing signal without creating issues, pull requests, or Slack notifications.

Covers:

* `req~verify-pom-file~1`

Needs: dsn

##### Fail Incomplete OSS Index Audits
`req~ossindex-audit-completeness~1`

Generated Maven CI and weekly dependency-check workflows must fail if any module reports missing OSS Index credentials or failure to fetch component reports. They must also fail on a nonzero Maven exit and retain the audit output in the job log without exposing credentials.

Rationale:

An incomplete scan can otherwise appear successful, concealing vulnerabilities.

Covers:

* `req~verify-pom-file~1`

Needs: dsn

##### Verify Maven Dependencies

`req~verify-maven-dependencies~1`

PK can verify that a project's pom file contains certain mandatory dependencies.

Covers:

* `req~verify-pom-file~1`

Needs: dsn

#### Verify changes_x.x.x.md file

`req~verify-changes_x.x.x.md-file~1`

PK verifies the content of the `doc/changes/changes_X.X.X.md` file for the project's current version.

Needs: req

##### Verify Dependency Changes Section in changes_x.x.x.md File

`req~verify-dependency-section-in-changes_x.x.x.md-file~1`

PK verifies that the `## Dependency Updates` section in the `changes_X.X.X.md` file contains a list of the project dependencies that were added, updated, or removed since the last release of the project. PK formats the report in a clear bulleted lists.

Covers:

* `req~verify-changes_x.x.x.md-file~1`

Needs: dsn

#### Verify Changelog.md File

`req~verify-changelog-file~1`

PK verifies that the `changelog.md` file exists and contains links to all `changes_x.x.x.md` files.

Needs: dsn

#### Verify dependencies.md File

`req~verify-dependencies-file~1`

PK verifies that the repository contains a `dependencies.md` file that contains a Markdown table with all dependencies, and their licenses. The table contains URL to dependency and license websites. PK groups the table into sections for compile, runtime, test and plugin dependencies.

The dependencies table also includes the build plugins.

Covers:

* [feat~verify-repo-setup~1](#verify-repository)

Needs: dsn

#### Verify README.md File

`req~verify-readme~1`

PK verifies that the README.md file:

* Contains certain build badges (CI status, sonar cloud analysis, ...).
* Contains a link to the dependencies.md file.
* Contains a link to the changelog.md file.

Covers:

* [`feat~verify-repo-setup~1`](#verify-repository)

Needs: dsn

#### Verify `LICENSE` File

`req~verify-license-file~1`

PK verifies that the project has a `LICENSE` file.

If not, PK can create the file with a MIT license and copyright statement for the current year.

Covers:

* [`feat~verify-repo-setup~1`](#verify-repository)

Needs: dsn

#### Verify `SECURITY.md` File

`req~verify-security.md-file~1`

PK verifies that the project has a `SECURITY.md` file with the expected content, including the URL for reporting vulnerabilities.

Covers:

* [`feat~verify-repo-setup~1`](#verify-repository)

Needs: dsn

#### Verify Gitignore File

`req~verify-gitignore-file~1`

PK verifies that the project has a `.gitignore` file.

It checks that the file contains certain required entries.

Needs: dsn

#### Verify Existence of Files

`req~verify-existence-of-files~1`

PK verifies that certain files exist in the repository. PK does not check content of these files.

Examples: `README.md`, `travis.yml`.

Covers:

* [`feat~verify-repo-setup~1`](#verify-repository)

Needs: dsn

#### Verify non Existence of Files

`req~verify-non-existence-of-files~1`

PK verifies that certain files do not exist in the repository.

Examples: obsolete workflows, including `.github/workflows/dependencies_update.yml`.

Rationale:

* From time to time we rename a required file. In that case, PK should make sure that the old version of the file no longer exists in the repositories.
* The dependency update workflow has been removed. During `fix`, PK deletes existing copies; during `verify`, PK reports an error while the obsolete workflow remains.

Covers:

* [`feat~verify-repo-setup~1`](#verify-repository)

Needs: dsn

### Mark Generated Files

`feat~mark-generated-files~1`

PK marks files it generates so repository hosting services can distinguish them from user-maintained source files.

Needs: req

#### Manage Generated File Attributes

`req~manage-generated-file-attributes~1`

PK manages `linguist-generated=true` attributes for generated files in `.gitattributes`. It preserves user-managed content in an existing file while ensuring the attributes for PK-generated files take precedence.

Covers:

* [`feat~mark-generated-files~1`](#mark-generated-files)

Needs: dsn

### Fix Findings

`feat~fix-findings~1`

Wherever possible, PK can automatically fix the validation findings.

Rationale:

Fixing the findings using PK improves productivity.

Needs: dsn

### Configuration

`feat~configuration~1`

PK allows users to configure the project with different templates.

Rationale:

Different projects require different project structures. For example, projects that are released on maven central need more maven plugins than other projects.

Needs: dsn

### Build Integration

PK can be integrated into the CI build so that it can break the Continuous Integration (CI) build if the project structure is invalid.

#### Maven Integration
`feat~mvn-integration~1`

PK can be integrated into the Maven lifecycle. By that, it can break the Continuous Integration (CI) build if the project structure is invalid.

Needs: dsn

#### Integration for Non-Maven Projects
`feat~non-mvn-integration~1`

PK can be integrated into non-Maven projects (e.g. Golang or NPM). By that, it can break the Continuous Integration (CI) build if the project structure is invalid.

Needs: dsn

### Support for Maven Projects

`feat~maven-project-support~0`

PK supports Maven projects, including the Maven-specific build and release artifacts required by supported release channels.

Rationale:

* PK generates Maven-specific templates and workflows.
* Maven Central deployment and GitHub release publication both depend on Maven artifact metadata.

Needs: req

#### Validate Maven Central Signing Key
`req~validate-maven-central-signing-key~0`

PK validates the GPG signing key configured for Maven Central releases before continuing the generated release workflow. If the private key is missing, the key or a signing subkey is expired, or the key cannot sign, PK fails with instructions to update the GPG key and passphrase secrets.

Rationale:

* Maven Central deployment otherwise fails late with a non-actionable signing error when a configured key is unusable.
* Validating the key before the release build avoids spending time on a release that cannot be deployed.

Covers:

* [`feat~maven-project-support~0`](#support-for-maven-projects)

Needs: dsn

#### Support Building With Multiple Java Versions
`feat~mvn-multiple-java-versions~1`

PK generates CI build scripts that allow building and testing Java projects with Java versions 11 and 17.

Rationale:

More and more libraries and tools for Java don't support Java 11 anymore, only Java 17 and later. At the same time we still need to support building projects for Java 11 (e.g. because they run in Exasol's UDFs). Examples:

* `sonar-maven-plugin` has deprecated analysis with Java 11 and will require Java 17 soon.
* A dependency of [error-code-crawler-maven-plugin](https://github.com/exasol/error-code-crawler-maven-plugin/) is only published for Java 17. In order to fix [a vulnerability](https://github.com/exasol/error-code-crawler-maven-plugin/issues/95) we need to upgrade the complete project to Java 17 and thus all projects that use error-code-crawler-maven-plugin.

Needs: dsn

#### Maven Wrapper
`req~maven-wrapper~1`

PK generates and verifies Maven Wrapper files for Maven-root projects so local commands, Project Keeper's Maven subprocesses, and generated GitHub workflows use the same pinned Maven version.

Rationale:

* Ensures using the same Maven version locally and in CI, avoiding issues like [#599](https://github.com/exasol/project-keeper/issues/599) or [#585](https://github.com/exasol/project-keeper/issues/585).
* Allows updating the Maven version independently of the verison provided by GitHub action runner.
* CI builds automatically cache Maven Wrapper om `~/.m2/wrapper/dists` with option `cache: maven` for `actions/setup-java`.

Needs: dsn

#### Maven Distribution Checksum Validation
`req~maven-distribution-checksum-validation~1`

PK generates Maven Wrapper configuration that validates the SHA-256 checksum of the downloaded Maven distribution before using it.

Rationale:

* Detects an inconsistent or tampered Maven distribution download before it is used.

Needs: dsn

#### JPMS-Safe Fat JARs
`req~mvn-jpms-safe-fat-jars~1`

PK generates `jar_artifact` assembly descriptors that exclude JPMS module descriptors from unpacked artifacts.

Covers:

* [`feat~maven-project-support~0`](#support-for-maven-projects)

Needs: dsn

### Support for Golang Projects
`feat~golang-project-support~1`

PK supports Golang projects.

Needs: req

#### Get Project Version
`req~golang-project-version~1`

PK can get the project version for Golang projects.

Needs: dsn

#### Get Licenses of Dependencies

`req~golang-dependency-licenses~1`

PK can retrieve the licenses of Golang dependencies.

Needs: dsn

#### Get Changed Dependency

`req~golang-changed-dependency~1`

PK can retrieve changed Golang dependencies that were added, updated or removed since the last release.

Covers:

* `feat~golang-project-support~1`

Needs: dsn

### Support for NPM Projects
`feat~npm-project-support~1`

Project Keeper supports projects using the Node Package Manager (NPM).

Needs: req

#### Get Project Version
`req~npm-project-version~1`

PK can get the project version for NPM projects.

Needs: dsn

#### Get Additional Information For Each Dependency
`req~npm-dependency-additional-information~1`

PK can retrieve the URL for downloading the artifacts of each NPM dependency.

Needs: dsn

#### Get Licenses of Dependencies
`req~npm-dependency-licenses~1`

PK can retrieve the licenses of NPM dependencies.

Needs: dsn

#### Get Changed Dependency
`req~npm-changed-dependency~1`

PK can retrieve changed NPM dependencies that were added, updated or removed since the last release.

Covers:
* `feat~npm-project-support~1`

Needs: dsn

#### Automatic Release
`req~auto-release~1`

PK automatically builds a new release whenever the `main` branch is updated.

Rationale:

* This reduces manual work, it's not necessary any more to manually run release-droid.
* Optionally the user can indicate to apply the changes, but postpone creating a release.

Covers:
* [`feat~maven-project-support~0`](#support-for-maven-projects)

Needs: dsn

#### Validate GitHub Release Title Length
`req~github-release-title-length~1`

PK verifies that the generated GitHub release title, formed from the project version, a separating space, and the code name in the current changes file, is no longer than 256 characters. This validation runs in both `verify` and `verify-release`.

Needs: dsn

#### Publish SPDX SBOMs with Releases
`req~publish-release-sboms~0`

PK generates SPDX SBOM files for Maven artifacts produced during a release and publishes them in all supported release channels.

Rationale:

* Downstream consumers need SBOMs from both Maven Central and GitHub releases.
* Projects using the `maven_central` and `jar_artifact` modules should not have to duplicate SBOM configuration.

Covers:
* [`feat~maven-project-support~0`](#support-for-maven-projects)

Needs: dsn

### Customizable Workflows
`feat~customize-workflows~1`

PK allows customizing generated GitHub workflows with project-specific build steps.

Rationale:
Currently some projects are already using customized workflows but needed to exclude them from PK generation. Allowing to customize workflows will simplify maintenance of GH workflows.

Needs: req

#### Preserve Workflow Comments
`req~preserve-workflow-comments~0`

PK preserves comments from GitHub workflow templates when generating and customizing workflows.

Covers:
* [`feat~customize-workflows~1`](#customizable-workflows)

Needs: dsn

#### Preserve Customization Comments
`req~preserve-customization-comments~2`

PK preserves comments associated with the `content` of inserted or replacement workflow steps when generating workflows. Comments on other configuration fields, including workflow environments and job permissions, are not transferred.

Rationale: Projects need to document workflow customizations and suppress accepted zizmor findings at the affected workflow nodes.

Covers:
* [`feat~customize-workflows~1`](#customizable-workflows)

Needs: dsn

#### Customize Release Artifacts
`req~customize-release-artifacts~0`

PK allows customizing the list of files that are attached to new GitHub releases in the `release.yml` workflow.

Rationale:
Some projects need to release custom files like executable `.jar` files or `.js` extensions.

Needs: dsn

Covers:
* [`feat~customize-workflows~1`](#customizable-workflows)

#### Customize Build Process
`req~customize-build-process~0`

PK allows adding pre and post steps during the build process as well as customizing the actual build step.

Rationale:
Some projects need to
* install additional tools like Go, Node
* prepare files (e.g. `test_config.properties`) with configuration and credentials
* prepare test infrastructure with `terraform init && terraform apply`
* pass additional environment variables (e.g. AWS credentials) to the build step
* attach files to the workflow (e.g. `classes.lst` for the S3 virtual schema)
* run cleanup steps like `terraform destroy`

Needs: dsn

Covers:
* [`feat~customize-workflows~1`](#customizable-workflows)
