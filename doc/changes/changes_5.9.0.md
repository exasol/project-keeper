# Project Keeper 5.9.0, released 2026-12-10

Code name: Verify Java Source Code Formatting

## Summary

Generated files now use a consistent Project Keeper notice ([#824](https://github.com/exasol/project-keeper/issues/824)).

Release notifications now use the official Slack GitHub Action and Slack message blocks. The notification text and run link remain, but the colored attachment border is no longer displayed. Slack delivery errors now fail the notification step.

This release also upgrades Maven Wrapper from `3.10.0` to `3.10.2`.

## Breaking Changes

* Removed the deprecated `lombok` module. Remove it from `.project-keeper.yml` before upgrading. Existing Lombok projects must manage their dependency, plugin, configuration file, and any delomboked source paths themselves.
* Maven builds now fail when Java code is not formatted according to the managed Eclipse settings (`.settings/org.eclipse.jdt.core.prefs`). Run `./mvnw spotless:apply` once after upgrading to reformat existing code.
* The upgraded `flatten-maven-plugin` now writes the flattened POM to `<module>/target/.flattened-pom.xml` instead of `<module>/.flattened-pom.xml`. Update any custom scripts, workflows, or tests that refer to the old location.

## Features

* #762: Verify and fix Java formatting with Spotless.
* #813: Preserve comments in inserted and replacement workflow steps, including zizmor suppression comments.
* #824: Generated files now use a consistent Project Keeper notice.
* #829: Removed lombok module.

## Bug Fixes

* #826: Fail generated OSS Index checks when credentials are missing or component reports cannot be fetched.

* #818: Make the required CI build check fail if a dependency fails, is skipped, or is cancelled.

## Security

* Updated `commons-codec:commons-codec` from 1.22.1 to 1.23.0 to address CVE-2026-119078 (misleading BLAKE3 key derivation documentation).
* Fixed CVE-2026-124077 (Git tree identifier collisions from NUL bytes) by updating `commons-codec:commons-codec` from 1.22.1 to 1.23.0.

* #819: Replace unsupported GitHub action for sending Slack messages with the official one.

## Dependency Updates

### Project Keeper Root Project

#### Plugin Dependency Updates

* Updated `org.apache.maven.plugins:maven-enforcer-plugin:3.6.3` to `3.7.0`

### Project Keeper Shared Model Classes

#### Compile Dependency Updates

* Updated `org.eclipse.jgit:org.eclipse.jgit:7.8.0.202609011348-r` to `7.8.1.202611041320-r`
* Updated `org.eclipse.yasson:yasson:3.0.5` to `3.0.7`

#### Test Dependency Updates

* Updated `org.mockito:mockito-core:5.24.0` to `5.25.0`

#### Plugin Dependency Updates

* Added `com.diffplug.spotless:spotless-maven-plugin:3.12.0`
* Updated `io.github.git-commit-id:git-commit-id-maven-plugin:10.0.1` to `10.0.2`
* Updated `org.apache.maven.plugins:maven-enforcer-plugin:3.6.3` to `3.7.0`
* Updated `org.codehaus.mojo:build-helper-maven-plugin:3.6.2` to `3.9.0`
* Updated `org.codehaus.mojo:flatten-maven-plugin:1.8.0` to `1.10.1`
* Updated `org.codehaus.mojo:versions-maven-plugin:2.23.0` to `2.26.0`
* Updated `org.sonarsource.scanner.maven:sonar-maven-plugin:5.8.0.7211` to `5.9.0.7382`

### Project Keeper Core

#### Compile Dependency Updates

* Updated `com.exasol:project-keeper-shared-model-classes:5.8.2` to `5.9.0`

#### Runtime Dependency Updates

* Updated `com.exasol:project-keeper-java-project-crawler:5.8.2` to `5.9.0`

#### Test Dependency Updates

* Updated `com.exasol:maven-plugin-integration-testing:1.1.5` to `2.0.0`
* Updated `com.exasol:project-keeper-shared-test-setup:5.8.2` to `5.9.0`
* Updated `org.mockito:mockito-junit-jupiter:5.24.0` to `5.25.0`

#### Plugin Dependency Updates

* Added `com.diffplug.spotless:spotless-maven-plugin:3.12.0`
* Updated `io.github.git-commit-id:git-commit-id-maven-plugin:10.0.1` to `10.0.2`
* Updated `org.apache.maven.plugins:maven-enforcer-plugin:3.6.3` to `3.7.0`
* Updated `org.codehaus.mojo:build-helper-maven-plugin:3.6.2` to `3.9.0`
* Updated `org.codehaus.mojo:exec-maven-plugin:3.6.4` to `3.8.0`
* Updated `org.codehaus.mojo:flatten-maven-plugin:1.8.0` to `1.10.1`
* Updated `org.codehaus.mojo:versions-maven-plugin:2.23.0` to `2.26.0`
* Updated `org.sonarsource.scanner.maven:sonar-maven-plugin:5.8.0.7211` to `5.9.0.7382`

### Project Keeper Command Line Interface

#### Compile Dependency Updates

* Updated `com.exasol:project-keeper-core:5.8.2` to `5.9.0`
* Updated `org.apache.maven:maven-model:3.10.0` to `3.10.2`

#### Test Dependency Updates

* Updated `com.exasol:project-keeper-shared-test-setup:5.8.2` to `5.9.0`

#### Plugin Dependency Updates

* Added `com.diffplug.spotless:spotless-maven-plugin:3.12.0`
* Updated `io.github.git-commit-id:git-commit-id-maven-plugin:10.0.1` to `10.0.2`
* Updated `org.apache.maven.plugins:maven-enforcer-plugin:3.6.3` to `3.7.0`
* Updated `org.codehaus.mojo:build-helper-maven-plugin:3.6.2` to `3.9.0`
* Updated `org.codehaus.mojo:flatten-maven-plugin:1.8.0` to `1.10.1`
* Updated `org.codehaus.mojo:versions-maven-plugin:2.23.0` to `2.26.0`
* Updated `org.sonarsource.scanner.maven:sonar-maven-plugin:5.8.0.7211` to `5.9.0.7382`

### Project Keeper Maven Plugin

#### Compile Dependency Updates

* Updated `com.exasol:project-keeper-core:5.8.2` to `5.9.0`

#### Test Dependency Updates

* Updated `com.exasol:maven-plugin-integration-testing:1.1.5` to `2.0.0`
* Updated `com.exasol:project-keeper-shared-test-setup:5.8.2` to `5.9.0`
* Updated `org.mockito:mockito-core:5.24.0` to `5.25.0`

#### Plugin Dependency Updates

* Added `com.diffplug.spotless:spotless-maven-plugin:3.12.0`
* Updated `io.github.git-commit-id:git-commit-id-maven-plugin:10.0.1` to `10.0.2`
* Updated `org.apache.maven.plugins:maven-enforcer-plugin:3.6.3` to `3.7.0`
* Updated `org.codehaus.mojo:build-helper-maven-plugin:3.6.2` to `3.9.0`
* Updated `org.codehaus.mojo:flatten-maven-plugin:1.8.0` to `1.10.1`
* Updated `org.codehaus.mojo:versions-maven-plugin:2.23.0` to `2.26.0`
* Updated `org.sonarsource.scanner.maven:sonar-maven-plugin:5.8.0.7211` to `5.9.0.7382`

### Project Keeper Java Project Crawler

#### Compile Dependency Updates

* Updated `com.exasol:project-keeper-shared-model-classes:5.8.2` to `5.9.0`
* Updated `org.eclipse.jgit:org.eclipse.jgit:7.8.0.202609011348-r` to `7.8.1.202611041320-r`

#### Test Dependency Updates

* Updated `com.exasol:maven-plugin-integration-testing:1.1.5` to `2.0.0`
* Updated `com.exasol:project-keeper-shared-test-setup:5.8.2` to `5.9.0`
* Updated `org.mockito:mockito-core:5.24.0` to `5.25.0`
* Updated `org.mockito:mockito-junit-jupiter:5.24.0` to `5.25.0`

#### Plugin Dependency Updates

* Added `com.diffplug.spotless:spotless-maven-plugin:3.12.0`
* Updated `io.github.git-commit-id:git-commit-id-maven-plugin:10.0.1` to `10.0.2`
* Updated `org.apache.maven.plugins:maven-enforcer-plugin:3.6.3` to `3.7.0`
* Updated `org.codehaus.mojo:build-helper-maven-plugin:3.6.2` to `3.9.0`
* Updated `org.codehaus.mojo:flatten-maven-plugin:1.8.0` to `1.10.1`
* Updated `org.codehaus.mojo:versions-maven-plugin:2.23.0` to `2.26.0`
* Updated `org.sonarsource.scanner.maven:sonar-maven-plugin:5.8.0.7211` to `5.9.0.7382`

### Project Keeper Shared Test Setup

#### Compile Dependency Updates

* Updated `com.exasol:project-keeper-shared-model-classes:5.8.2` to `5.9.0`

#### Plugin Dependency Updates

* Added `com.diffplug.spotless:spotless-maven-plugin:3.12.0`
* Updated `io.github.git-commit-id:git-commit-id-maven-plugin:10.0.1` to `10.0.2`
* Updated `org.apache.maven.plugins:maven-enforcer-plugin:3.6.3` to `3.7.0`
* Updated `org.codehaus.mojo:flatten-maven-plugin:1.8.0` to `1.10.1`
* Updated `org.codehaus.mojo:versions-maven-plugin:2.23.0` to `2.26.0`
* Updated `org.sonarsource.scanner.maven:sonar-maven-plugin:5.8.0.7211` to `5.9.0.7382`
