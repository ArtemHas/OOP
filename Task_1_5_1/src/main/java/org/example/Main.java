package org.example;

/** Demonstrates the Markdown element hierarchy and table builder. */
public final class Main {
    private Main() { }
    public static void main(String[] args) {
        Table table = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_LEFT)
                .withRowLimit(8)
                .addRow("Index", "Random")
                .addRow(1, new Text.Bold("8"))
                .addRow(2, 2)
                .addRow(3, 3)
                .build();
        System.out.println(table);
    }
}
