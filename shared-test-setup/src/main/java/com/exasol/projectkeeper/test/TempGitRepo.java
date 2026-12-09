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
public final class TempGitRepo implements AutoCloseable {
    private final Path directory;
    private final Git git;

    private TempGitRepo(final Path directory, final Git git) {
        this.directory = directory;
        this.git = git;
    }

    public static TempGitRepo init(final Path directory) throws GitAPIException {
        return new TempGitRepo(directory, Git.init().setDirectory(directory.toFile()).call());
    }

    public static TempGitRepo open(final Path directory) throws IOException {
        return new TempGitRepo(directory, Git.open(directory.toFile()));
    }

    public TempGitRepo addAll() throws IOException {
        try (var paths = Files.walk(this.directory)) {
            paths.filter(Files::isRegularFile).forEach(path -> {
                try {
                    add(this.directory.relativize(path).toString().replace(FileSystems.getDefault().getSeparator(), "/"));
                } catch (final GitAPIException exception) {
                    throw new IllegalStateException("Unable to add file '" + path + "' to temporary Git repository.", exception);
                }
            });
        }
        return this;
    }

    public TempGitRepo add(final String path) throws GitAPIException {
        this.git.add().addFilepattern(path).call();
        return this;
    }

    public TempGitRepo commit() throws GitAPIException {
        return commit("default commit message");
    }

    public TempGitRepo commit(final String message) throws GitAPIException {
        return this.commit(message, false);
    }

    public TempGitRepo commitAllowEmpty(final String message) throws GitAPIException {
        return this.commit(message, true);
    }

    private TempGitRepo commit(final String message, final boolean allowEmpty) throws GitAPIException {
        this.git.commit().setSign(false).setMessage(message).setAllowEmpty(allowEmpty).call();
        return this;
    }

    public TempGitRepo createTag(final String name) throws GitAPIException {
        this.git.tag().setSigned(false).setName(name).call();
        return this;
    }

    @Override
    public void close() {
        this.git.close();
    }
}
