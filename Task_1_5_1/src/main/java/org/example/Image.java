package org.example;

import java.util.Objects;

/** Markdown image. */
public final class Image extends Element {
    private final String alt, url;
    public Image(String alt, String url) { this.alt = Objects.requireNonNull(alt); this.url = Objects.requireNonNull(url); }
    @Override public String serialize() { return "![" + alt + "](" + url + ")"; }
}
