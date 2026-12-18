package org.example;

import java.util.Objects;

/** A checked or unchecked Markdown task. */
public final class TaskItem extends Element {
    private final String text;
    private final boolean done;

    /**
     * Creates a checklist item.
     *
     * @param text task description
     * @param done whether the task is checked
     * @throws NullPointerException if text is null
     */
    public TaskItem(String text, boolean done) {
        this.text = Objects.requireNonNull(text);
        this.done = done;
    }

    /**
     * Serializes this task as a Markdown checkbox item.
     *
     * @return Markdown task item
     */
    @Override
    public String serialize() {
        return "- [" + (done ? "x" : " ") + "] " + text;
    }
}
