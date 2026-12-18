package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Markdown table. Use {@link Builder} to configure columns and rows. */
public final class Table extends Element {
    public static final int ALIGN_LEFT = 0, ALIGN_CENTER = 1, ALIGN_RIGHT = 2;
    private final List<List<String>> rows;
    private final int[] alignments;
    private final int rowLimit;

    private Table(List<List<String>> rows, int[] alignments, int rowLimit) {
        this.rows = rows; this.alignments = alignments; this.rowLimit = rowLimit;
    }

    @Override public String serialize() {
        if (rows.isEmpty()) return "";
        int columns = rows.get(0).size();
        int[] widths = new int[columns];
        for (List<String> row : rows) for (int c = 0; c < columns; c++) widths[c] = Math.max(widths[c], row.get(c).length());
        for (int c = 0; c < columns; c++) widths[c] = Math.max(widths[c], 3);
        StringBuilder out = new StringBuilder(row(rows.get(0), widths)).append('\n');
        List<String> separators = new ArrayList<>();
        for (int c = 0; c < columns; c++) {
            int width = widths[c];
            String dashes = "-".repeat(width);
            separators.add(alignments[c] == ALIGN_LEFT ? ":" + dashes.substring(1)
                    : alignments[c] == ALIGN_RIGHT ? dashes.substring(0, width - 1) + ":"
                    : ":" + "-".repeat(Math.max(1, width - 2)) + ":");
        }
        out.append(row(separators, widths));
        int count = Math.min(rowLimit, rows.size() - 1);
        for (int i = 1; i <= count; i++) out.append('\n').append(row(rows.get(i), widths));
        return out.toString();
    }

    private String row(List<String> cells, int[] widths) {
        StringBuilder result = new StringBuilder("|");
        for (int i = 0; i < cells.size(); i++) {
            String value = cells.get(i);
            int padding = widths[i] - value.length();
            int left = alignments[i] == ALIGN_RIGHT ? padding : alignments[i] == ALIGN_CENTER ? padding / 2 : 0;
            int right = padding - left;
            result.append(' ').append(" ".repeat(left)).append(value).append(" ".repeat(right)).append(" |");
        }
        return result.toString();
    }

    /** Mutable construction helper; {@link #build()} returns an immutable table. */
    public static final class Builder {
        private final List<List<String>> rows = new ArrayList<>();
        private int[] alignments;
        private int rowLimit = Integer.MAX_VALUE;

        public Builder withAlignments(int... values) {
            Objects.requireNonNull(values, "alignments");
            for (int value : values) if (value < ALIGN_LEFT || value > ALIGN_RIGHT) throw new IllegalArgumentException("Unknown alignment");
            alignments = values.clone(); return this;
        }
        public Builder withRowLimit(int limit) { if (limit < 0) throw new IllegalArgumentException("Row limit cannot be negative"); rowLimit = limit; return this; }
        public Builder addRow(Object... cells) {
            Objects.requireNonNull(cells, "cells");
            List<String> row = new ArrayList<>();
            for (Object cell : cells) row.add(cell instanceof Element ? ((Element) cell).serialize() : String.valueOf(Objects.requireNonNull(cell, "cell")));
            if (!rows.isEmpty() && row.size() != rows.get(0).size()) throw new IllegalArgumentException("All rows must have the same number of cells");
            rows.add(List.copyOf(row)); return this;
        }
        public Table build() {
            if (rows.isEmpty()) throw new IllegalStateException("A table needs a header row");
            int columns = rows.get(0).size();
            if (alignments != null && alignments.length != columns) throw new IllegalStateException("Alignment count must match columns");
            int[] actual = alignments == null ? new int[columns] : alignments.clone();
            return new Table(List.copyOf(rows), actual, rowLimit);
        }
    }
}
