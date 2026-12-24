package org.example;

import java.util.Objects;

/** Represents a Markdown block quote. */
public final class Quote extends Element {
    private final String text;

    /**
     * Creates a block quote.
     *
     * @param text quoted text, possibly containing multiple lines
     * @throws NullPointerException if text is null
     */
    public Quote(String text) {
        this.text = Objects.requireNonNull(text, "text");
    }

    /**
     * Serializes each line as a Markdown quote line.
     *
     * @return Markdown block quote
     */
    @Override
    public String serialize() {
        return text.lines()
                .map(line -> "> " + line)
                .reduce((first, second) -> first + "\n" + second)
                .orElse(">");
    }
}
