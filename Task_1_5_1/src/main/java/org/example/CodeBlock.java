package org.example;

import java.util.Objects;

/** Represents a fenced code block with an optional language. */
public final class CodeBlock extends Element {
    private final String code;
    private final String language;

    /**
     * Creates a code block without a language label.
     *
     * @param code source code
     */
    public CodeBlock(String code) {
        this(code, "");
    }

    /**
     * Creates a code block with a language label.
     *
     * @param code source code
     * @param language language identifier shown after the opening fence
     */
    public CodeBlock(String code, String language) {
        this.code = Objects.requireNonNull(code);
        this.language = Objects.requireNonNull(language);
    }

    /**
     * Serializes the code as a fenced Markdown block.
     *
     * @return fenced code block
     */
    @Override
    public String serialize() {
        return "```" + language + "\n" + code
                + (code.endsWith("\n") ? "" : "\n") + "```";
    }
}
