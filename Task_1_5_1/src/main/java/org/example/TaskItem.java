package org.example;

import java.util.Objects;

/** A checked or unchecked Markdown task. */
public final class TaskItem extends Element {
    private final String text;
    private final boolean done;
    public TaskItem(String text, boolean done) { this.text = Objects.requireNonNull(text); this.done = done; }
    @Override public String serialize() { return "- [" + (done ? "x" : " ") + "] " + text; }
}
