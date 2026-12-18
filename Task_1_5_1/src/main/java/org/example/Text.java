package org.example;

import java.util.Objects;

/** Plain text and its common inline formatting. */
public class Text extends Element {
    private final String value;
    private final String marker;

    public Text(String value) { this(value, ""); }
    protected Text(String value, String marker) {
        this.value = Objects.requireNonNull(value, "value");
        this.marker = marker;
    }
    @Override public String serialize() { return marker + value + marker; }
    public static class Bold extends Text { public Bold(String value) { super(value, "**"); } }
    public static class Italic extends Text { public Italic(String value) { super(value, "*"); } }
    public static class Strikethrough extends Text { public Strikethrough(String value) { super(value, "~~"); } }
    public static class InlineCode extends Text { public InlineCode(String value) { super(value, "`"); } }
}
