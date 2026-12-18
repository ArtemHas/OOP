package org.example;

import java.util.Objects;

/** Markdown hyperlink. */
public final class Link extends Element {
    private final String label, url;
    public Link(String label, String url) { this.label = Objects.requireNonNull(label); this.url = Objects.requireNonNull(url); }
    @Override public String serialize() { return "[" + label + "](" + url + ")"; }
}
