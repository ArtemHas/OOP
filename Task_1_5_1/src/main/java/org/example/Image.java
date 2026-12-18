package org.example;

import java.util.Objects;

/** Represents a Markdown image. */
public final class Image extends Element {
    private final String alt;
    private final String url;

    /**
     * Creates an image with alternative text and a destination URL.
     *
     * @param alt alternative text
     * @param url image URL
     * @throws NullPointerException if alt or url is null
     */
    public Image(String alt, String url) {
        this.alt = Objects.requireNonNull(alt);
        this.url = Objects.requireNonNull(url);
    }

    /**
     * Serializes this image using Markdown image syntax.
     *
     * @return Markdown image
     */
    @Override
    public String serialize() {
        return "![" + alt + "](" + url + ")";
    }
}
