package org.example;

/** Base type for immutable Markdown elements. */
public abstract class Element {
    /** @return this element serialized as Markdown */
    public abstract String serialize();

    @Override
    public final String toString() { return serialize(); }

    @Override
    public final boolean equals(Object other) {
        return this == other || other != null && getClass() == other.getClass()
                && serialize().equals(((Element) other).serialize());
    }

    @Override
    public final int hashCode() { return 31 * getClass().hashCode() + serialize().hashCode(); }
}
