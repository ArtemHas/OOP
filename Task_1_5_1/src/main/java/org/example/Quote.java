package org.example;

import java.util.Objects;

/** Markdown block quote. */
public final class Quote extends Element {
    private final String text;
    public Quote(String text) { this.text = Objects.requireNonNull(text, "text"); }
    @Override public String serialize() { return text.lines().map(line -> "> " + line).reduce((a,b) -> a + "\n" + b).orElse(">"); }
}
