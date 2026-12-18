package org.example;

import java.util.Objects;

/** Fenced code block with an optional language. */
public final class CodeBlock extends Element {
    private final String code, language;
    public CodeBlock(String code) { this(code, ""); }
    public CodeBlock(String code, String language) { this.code = Objects.requireNonNull(code); this.language = Objects.requireNonNull(language); }
    @Override public String serialize() { return "```" + language + "\n" + code + (code.endsWith("\n") ? "" : "\n") + "```"; }
}
