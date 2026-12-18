package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Represents an ordered or unordered Markdown list. */
public final class MarkdownList extends Element {
    private final List<String> items;
    private final boolean ordered;

    /**
     * Creates an ordered or unordered list.
     *
     * @param items list item text
     * @param ordered whether to number the items
     * @throws NullPointerException if the list or any item is null
     */
    public MarkdownList(List<String> items, boolean ordered) {
        this.items = List.copyOf(items);
        this.items.forEach(Objects::requireNonNull);
        this.ordered = ordered;
    }

    /**
     * Serializes the items as a Markdown list.
     *
     * @return Markdown list
     */
    @Override public String serialize() {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            String prefix = ordered ? (i + 1) + ". " : "- ";
            lines.add(prefix + items.get(i));
        }
        return lines.stream().collect(Collectors.joining("\n"));
    }
}
