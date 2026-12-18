package org.example;

import java.util.Objects;

/** Represents a Markdown heading. */
public final class Heading extends Element {
    private final int level;
    private final String text;

    /**
     * Creates a heading at the given Markdown level.
     *
     * @param level heading level from 1 to 6
     * @param text heading text
     * @throws IllegalArgumentException if the level is outside 1 through 6
     * @throws NullPointerException if text is null
     */
    public Heading(int level, String text) {
        if (level < 1 || level > 6) {
            throw new IllegalArgumentException("Heading level must be 1..6");
        }
        this.level = level;
        this.text = Objects.requireNonNull(text, "text");
    }

    /**
     * Serializes this heading with the corresponding number of hash marks.
     *
     * @return Markdown heading
     */
    @Override
    public String serialize() {
        return "#".repeat(level) + " " + text;
    }
}
