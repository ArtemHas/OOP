package org.example;

import java.util.Objects;

/** Represents plain text and common inline Markdown formatting. */
public class Text extends Element {
    private final String value;
    private final String marker;

    /**
     * Creates plain text without formatting markers.
     *
     * @param value text content
     * @throws NullPointerException if value is null
     */
    public Text(String value) {
        this(value, "");
    }

    /**
     * Creates text surrounded by the specified marker.
     *
     * @param value text content
     * @param marker formatting marker placed before and after the text
     * @throws NullPointerException if value is null
     */
    public Text(String value, String marker) {
        this.value = Objects.requireNonNull(value, "value");
        this.marker = marker;
    }

    /**
     * Serializes the text with its formatting markers.
     *
     * @return formatted Markdown text
     */
    @Override
    public String serialize() {
        return marker + value + marker;
    }

    /** Text rendered in bold. */
    public static class Bold extends Text {
        /**
         * Creates bold text.
         *
         * @param value text to render in bold
         */
        public Bold(String value) {
            super(value, "**");
        }
    }

    /** Text rendered in italics. */
    public static class Italic extends Text {
        /**
         * Creates italic text.
         *
         * @param value text to render in italics
         */
        public Italic(String value) {
            super(value, "*");
        }
    }

    /** Text rendered with strikethrough. */
    public static class Strikethrough extends Text {
        /**
         * Creates strikethrough text.
         *
         * @param value text to render with strikethrough
         */
        public Strikethrough(String value) {
            super(value, "~~");
        }
    }

    /** Text rendered as inline code. */
    public static class InlineCode extends Text {
        /**
         * Creates inline code.
         *
         * @param value text to render as inline code
         */
        public InlineCode(String value) {
            super(value, "`");
        }
    }
}
