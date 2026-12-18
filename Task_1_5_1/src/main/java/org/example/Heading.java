package org.example;

import java.util.Objects;

/** Markdown heading. */
public final class Heading extends Element {
    private final int level;
    private final String text;
    public Heading(int level, String text) {
        if (level < 1 || level > 6) throw new IllegalArgumentException("Heading level must be 1..6");
        this.level = level;
        this.text = Objects.requireNonNull(text, "text");
    }
    @Override public String serialize() { return "#".repeat(level) + " " + text; }
}
