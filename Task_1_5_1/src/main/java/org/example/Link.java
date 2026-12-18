package org.example;

import java.util.Objects;

/** Represents a Markdown hyperlink. */
public final class Link extends Element {
    private final String label;
    private final String url;

    /**
     * Creates a hyperlink.
     *
     * @param label visible link text
     * @param url link destination
     * @throws NullPointerException if label or url is null
     */
    public Link(String label, String url) {
        this.label = Objects.requireNonNull(label);
        this.url = Objects.requireNonNull(url);
    }

    /**
     * Serializes this link using Markdown link syntax.
     *
     * @return Markdown hyperlink
     */
    @Override
    public String serialize() {
        return "[" + label + "](" + url + ")";
    }
}
