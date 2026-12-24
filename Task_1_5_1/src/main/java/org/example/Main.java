package org.example;

/** Demonstrates the Markdown element hierarchy and table builder. */
public final class Main {
    /** Prevents construction of this utility class. */
    private Main() { }

    /**
     * Builds and prints a sample Markdown table.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        Table table = new Table.Builder()

                .withAlignments(Table.Alignment.RIGHT, Table.Alignment.LEFT)
                .withRowLimit(8)
                .addRow("Index", "Random")
                .addRow(1, new Text.Bold("8"))
                .addRow(2, 2)
                .addRow(3, 3)
                .build();
        System.out.println(table);
    }
}
