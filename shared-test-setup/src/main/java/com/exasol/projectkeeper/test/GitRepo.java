package com.exasol.projectkeeper.test;

import java.io.IOException;
import java.nio.file.*;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;

/**
 * A temporary Git repository for tests, independent of user signing settings.
 * <p>
 * This avoids issues when commit signing is enabled on developer machines.
 */
public final class GitRepo implements AutoCloseable {
    private final Path directory;
    private final Git git;

    private GitRepo(final Path directory, final Git git) {
        this.directory = directory;
        this.git = git;
    }

    public static GitRepo init(final Path directory) throws GitAPIException {
        return new GitRepo(directory, Git.init().setDirectory(directory.toFile()).call());
    }

    public static GitRepo open(final Path directory) throws IOException {
        return new GitRepo(directory, Git.open(directory.toFile()));
    }

    public GitRepo addAll() throws IOException {
        try (var paths = Files.walk(this.directory)) {
            paths.filter(Files::isRegularFile).forEach(path -> {
                try {
                    add(this.directory.relativize(path).toString().replace(FileSystems.getDefault().getSeparator(), "/"));
                } catch (final GitAPIException exception) {
                    throw new IllegalStateException(exception);
                }
            });
        }
        return this;
    }

    public GitRepo add(final String path) throws GitAPIException {
        this.git.add().addFilepattern(path).call();
        return this;
    }

    public GitRepo commit() throws GitAPIException {
        return commit("default commit message", false);
    }

    public GitRepo commit(final String message, final boolean allowEmpty) throws GitAPIException {
        this.git.commit().setSign(false).setMessage(message).setAllowEmpty(allowEmpty).call();
        return this;
    }

    public GitRepo createTag(final String name) throws GitAPIException {
        this.git.tag().setSigned(false).setName(name).call();
        return this;
    }

    @Override
    public void close() {
        this.git.close();
    }
}
