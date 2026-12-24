package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a Markdown table. Use {@link Builder} to create one.
 */
public final class Table extends Element {
    /**
     * Specifies how a column is aligned.
     */
    public enum Alignment {
        /** Aligns cells to the left. */
        LEFT,
        /** Centers cells. */
        CENTER,
        /** Aligns cells to the right. */
        RIGHT
    }

    private record Column(Alignment alignment, List<String> cells) {
    }

    private final List<Column> columns;
    private final int rowLimit;

    private Table(List<Column> columns, int rowLimit) {
        this.columns = columns;
        this.rowLimit = rowLimit;
    }

    /**
     * Serializes the header, alignment row, and configured number of data rows.
     *
     * @return Markdown table
     */
    @Override
    public String serialize() {
        if (columns.isEmpty()) {
            return "";
        }
        int[] widths = new int[columns.size()];
        for (int i = 0; i < columns.size(); i++) {
            widths[i] = 3;
            for (String cell : columns.get(i).cells()) {
                widths[i] = Math.max(widths[i], cell.length());
            }
        }
        StringBuilder out = new StringBuilder(row(0, widths)).append('\n');
        List<String> separators = new ArrayList<>();
        for (int i = 0; i < columns.size(); i++) {
            int width = widths[i];
            String separator = switch (columns.get(i).alignment()) {
                case LEFT -> ":" + "-".repeat(width - 1);
                case CENTER -> ":" + "-".repeat(width - 2) + ":";
                case RIGHT -> "-".repeat(width - 1) + ":";
            };
            separators.add(separator);
        }
        out.append(formatRow(separators, widths));
        int count = Math.min(rowLimit, columns.get(0).cells().size() - 1);
        for (int i = 1; i <= count; i++) {
            out.append('\n').append(row(i, widths));
        }
        return out.toString();
    }

    private String row(int index, int[] widths) {
        List<String> cells = new ArrayList<>();
        for (Column column : columns) {
            cells.add(column.cells().get(index));
        }
        return formatRow(cells, widths);
    }

    private String formatRow(List<String> cells, int[] widths) {
        StringBuilder result = new StringBuilder("|");
        for (int i = 0; i < cells.size(); i++) {
            String value = cells.get(i);
            int padding = widths[i] - value.length();
            int left = switch (columns.get(i).alignment()) {
                case LEFT -> 0;
                case CENTER -> padding / 2;
                case RIGHT -> padding;
            };
            result.append(' ')
                    .append(" ".repeat(left))
                    .append(value)
                    .append(" ".repeat(padding - left))
                    .append(" |");
        }
        return result.toString();
    }

    /**
     * Collects rows and column alignments to construct a table.
     */
    public static final class Builder {
        private final List<List<String>> rows = new ArrayList<>();
        private Alignment[] alignments;
        private int rowLimit = Integer.MAX_VALUE;

        /**
         * Creates a builder with default left alignment and no row limit.
         */
        public Builder() {
        }

        /**
         * Sets the alignment of each column in header order.
         *
         * @param values one alignment per column
         * @return this builder
         */
        public Builder withAlignments(Alignment... values) {
            Objects.requireNonNull(values, "alignments");
            for (Alignment value : values) {
                Objects.requireNonNull(value, "alignment");
            }
            alignments = values.clone();
            return this;
        }

        /**
         * Sets the maximum number of data rows to serialize.
         *
         * @param limit maximum number of rows excluding the header
         * @return this builder
         * @throws IllegalArgumentException if the limit is negative
         */
        public Builder withRowLimit(int limit) {
            if (limit < 0) {
                throw new IllegalArgumentException("Row limit cannot be negative");
            }
            rowLimit = limit;
            return this;
        }

        /**
         * Adds a row. The first row is the header.
         *
         * @param cells values for the row
         * @return this builder
         * @throws IllegalArgumentException if the row has a different number of cells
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
         * Builds a table by assigning each alignment to its column of cells.
         *
         * @return the constructed table
         * @throws IllegalStateException if the header or column alignments are invalid
         */
        public Table build() {
            if (rows.isEmpty()) {
                throw new IllegalStateException("A table needs a header row");
            }
            int count = rows.get(0).size();
            if (alignments != null && alignments.length != count) {
                throw new IllegalStateException("Alignment count must match columns");
            }
            List<Column> columns = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                Alignment alignment = alignments == null ? Alignment.LEFT : alignments[i];
                List<String> cells = new ArrayList<>();
                for (List<String> row : rows) {
                    cells.add(row.get(i));
                }
                columns.add(new Column(alignment, List.copyOf(cells)));
            }
            return new Table(List.copyOf(columns), rowLimit);
        }
    }
}
