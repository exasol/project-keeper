package com.exasol.projectkeeper.validators;

/** Common notice for files generated and maintained by Project Keeper. */
public final class GeneratedFileNotice {
    /** Notice text without comment delimiters. */
    public static final String TEXT = "Generated and maintained by https://github.com/exasol/project-keeper";

    /** Notice formatted as an HTML comment. */
    public static final String HTML_COMMENT = "<!-- " + TEXT + " -->";

    /** Notice formatted as an Markdown comment. */
    public static final String MARKDOWN_COMMENT = HTML_COMMENT;

    /** Notice formatted as a YAML comment. */
    public static final String YAML_COMMENT = "# " + TEXT;

    private GeneratedFileNotice() {
    }
}
