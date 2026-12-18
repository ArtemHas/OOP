package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Ordered or unordered list. */
public final class MarkdownList extends Element {
    private final List<String> items;
    private final boolean ordered;
    public MarkdownList(List<String> items, boolean ordered) { this.items = List.copyOf(items); this.items.forEach(Objects::requireNonNull); this.ordered = ordered; }
    @Override public String serialize() {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) lines.add(ordered ? (i + 1) + ". " + items.get(i) : "- " + items.get(i));
        return lines.stream().collect(Collectors.joining("\n"));
    }
}
