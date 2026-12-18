package org.example;

/** Represents a Markdown element that can be serialized as text. */
public abstract class Element {
    /** Creates a Markdown element. */
    protected Element() {
    }

    /**
     * Serializes this element as Markdown.
     *
     * @return this element serialized as Markdown
     */
    public abstract String serialize();

    /**
     * Returns the Markdown representation of this element.
     *
     * @return serialized Markdown
     */
    @Override
    public String toString() {
        return serialize();
    }

    /**
     * Compares elements by concrete type and serialized Markdown.
     *
     * @param other object to compare with
     * @return {@code true} when both elements have the same type and Markdown
     */
    @Override
    public final boolean equals(Object other) {
        return this == other
                || other != null
                && getClass() == other.getClass()
                && serialize().equals(((Element) other).serialize());
    }

    /**
     * Returns a hash code based on the concrete type and serialized Markdown.
     *
     * @return hash code for this element
     */
    @Override
    public final int hashCode() {
        return 31 * getClass().hashCode() + serialize().hashCode();
    }
}
