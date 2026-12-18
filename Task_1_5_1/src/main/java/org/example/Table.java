package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Markdown table. Use {@link Builder} to configure columns and rows. */
public final class Table extends Element {
    /** Alignment constant for left-aligned columns. */
    public static final int ALIGN_LEFT = 0;
    /** Alignment constant for centered columns. */
    public static final int ALIGN_CENTER = 1;
    /** Alignment constant for right-aligned columns. */
    public static final int ALIGN_RIGHT = 2;
    private final List<List<String>> rows;
    private final int[] alignments;
    private final int rowLimit;

    private Table(List<List<String>> rows, int[] alignments, int rowLimit) {
        this.rows = rows;
        this.alignments = alignments;
        this.rowLimit = rowLimit;
    }

    /**
     * Serializes the header, alignment row, and configured number of data rows.
     *
     * @return Markdown table
     */
    @Override
    public String serialize() {
        if (rows.isEmpty()) {
            return "";
        }
        int columns = rows.get(0).size();
        int[] widths = new int[columns];
        for (List<String> row : rows) {
            for (int c = 0; c < columns; c++) {
                widths[c] = Math.max(widths[c], row.get(c).length());
            }
        }
        for (int c = 0; c < columns; c++) {
            widths[c] = Math.max(widths[c], 3);
        }
        StringBuilder out = new StringBuilder(row(rows.get(0), widths)).append('\n');
        List<String> separators = new ArrayList<>();
        for (int c = 0; c < columns; c++) {
            int width = widths[c];
            String dashes = "-".repeat(width);
            separators.add(alignments[c] == ALIGN_LEFT ? ":" + dashes.substring(1)
                    : alignments[c] == ALIGN_RIGHT ? dashes.substring(0, width - 1) + ":"
                    : ":" + "-".repeat(width - 2) + ":");
        }
        out.append(row(separators, widths));
        int count = Math.min(rowLimit, rows.size() - 1);
        for (int i = 1; i <= count; i++) {
            out.append('\n').append(row(rows.get(i), widths));
        }
        return out.toString();
    }

    private String row(List<String> cells, int[] widths) {
        StringBuilder result = new StringBuilder("|");
        for (int i = 0; i < cells.size(); i++) {
            String value = cells.get(i);
            int padding = widths[i] - value.length();
            int left = 0;
            if (alignments[i] == ALIGN_RIGHT) {
                left = padding;
            } else if (alignments[i] == ALIGN_CENTER) {
                left = padding / 2;
            }
            int right = padding - left;
            result.append(' ')
                    .append(" ".repeat(left))
                    .append(value)
                    .append(" ".repeat(right))
                    .append(" |");
        }
        return result.toString();
    }

    /** Mutable construction helper; {@link #build()} returns an immutable table. */
    public static final class Builder {
        private final List<List<String>> rows = new ArrayList<>();
        private int[] alignments;
        private int rowLimit = Integer.MAX_VALUE;

        /** Creates a builder with default left alignment and no row limit. */
        public Builder() {
        }

        /**
         * Sets the alignment for each column.
         *
         * @param values alignment constants, one for each table column
         * @return this builder
         * @throws NullPointerException if values is null
         * @throws IllegalArgumentException if an alignment constant is unknown
         */
        public Builder withAlignments(int... values) {
            Objects.requireNonNull(values, "alignments");
            for (int value : values) {
                if (value < ALIGN_LEFT || value > ALIGN_RIGHT) {
                    throw new IllegalArgumentException("Unknown alignment");
                }
            }
            alignments = values.clone();
            return this;
        }

        /**
         * Sets the maximum number of data rows included in the table.
         *
         * @param limit maximum number of data rows, excluding the header
         * @return this builder
         * @throws IllegalArgumentException if limit is negative
         */
        public Builder withRowLimit(int limit) {
            if (limit < 0) {
                throw new IllegalArgumentException("Row limit cannot be negative");
            }
            rowLimit = limit;
            return this;
        }

        /**
         * Adds a row to the table. The first row is used as the header.
         * Element values are serialized as Markdown; other values use their string form.
         *
         * @param cells values for the row
         * @return this builder
         * @throws NullPointerException if cells or any cell is null
         * @throws IllegalArgumentException if the row has a different cell count than the header
         */
        public Builder addRow(Object... cells) {
            Objects.requireNonNull(cells, "cells");
            List<String> row = new ArrayList<>();
            for (Object cell : cells) {
                String value = cell instanceof Element
                        ? ((Element) cell).serialize()
                        : String.valueOf(Objects.requireNonNull(cell, "cell"));
                row.add(value);
            }
            if (!rows.isEmpty() && row.size() != rows.get(0).size()) {
                throw new IllegalArgumentException(
                        "All rows must have the same number of cells");
            }
            rows.add(List.copyOf(row));
            return this;
        }

        /**
         * Builds an immutable table from the configured header, rows, and options.
         *
         * @return the constructed table
         * @throws IllegalStateException if no header exists or alignments do not match the columns
         */
        public Table build() {
            if (rows.isEmpty()) {
                throw new IllegalStateException("A table needs a header row");
            }
            int columns = rows.get(0).size();
            if (alignments != null && alignments.length != columns) {
                throw new IllegalStateException("Alignment count must match columns");
            }
            int[] actual = alignments == null ? new int[columns] : alignments.clone();
            return new Table(List.copyOf(rows), actual, rowLimit);
        }
    }
}
