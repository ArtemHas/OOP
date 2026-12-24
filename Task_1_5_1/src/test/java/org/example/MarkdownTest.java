package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests Markdown serialization and element equality. */
class MarkdownTest {
    /** Checks plain text and each inline formatting style. */
    @Test
    void textFormattingTest() {
        assertEquals("plain", new Text("plain").serialize());
        assertEquals("**bold**", new Text.Bold("bold").serialize());
        assertEquals("*italic*", new Text.Italic("italic").serialize());
        assertEquals("~~deleted~~", new Text.Strikethrough("deleted").serialize());
        assertEquals("`code`", new Text.InlineCode("code").serialize());
    }

    /** Checks serialization of the non-table Markdown element types. */
    @Test
    void blockAndInlineElementsTest() {
        assertEquals("### Heading", new Heading(3, "Heading").serialize());
        assertEquals("> first\n> second", new Quote("first\nsecond").serialize());
        assertEquals("[label](https://example.org)",
                new Link("label", "https://example.org").serialize());
        assertEquals("![alt](image.png)", new Image("alt", "image.png").serialize());
        assertEquals("- [x] done", new TaskItem("done", true).serialize());
        assertEquals("- [ ] todo", new TaskItem("todo", false).serialize());
        assertEquals("1. first\n2. second",
                new MarkdownList(List.of("first", "second"), true).serialize());
        assertEquals("- first\n- second",
                new MarkdownList(List.of("first", "second"), false).serialize());
        assertEquals("```java\nint value = 1;\n```",
                new CodeBlock("int value = 1;", "java").serialize());
        assertEquals("```\nline\n```", new CodeBlock("line").serialize());
    }

    /** Checks element equality, hash codes, and string conversion. */
    @Test
    void elementEqualityTest() {
        Element first = new Text.Bold("same");
        Element second = new Text.Bold("same");
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, new Text.Italic("same"));
        assertNotEquals(first, new Text.Bold("different"));
        assertEquals("**same**", first.toString());
    }

    /** Checks table builder options, embedded elements, row limits, and equality. */
    @Test
    void tableBuilderTest() {
        Table table = new Table.Builder()
                .withAlignments(Table.Alignment.RIGHT, Table.Alignment.LEFT)
                .withRowLimit(1)
                .addRow("Index", "Random")
                .addRow(1, new Text.Bold("8"))
                .addRow(2, 2)
                .build();

        assertEquals("| Index | Random |\n| ----: | :----- |\n|     1 | **8**  |",
                table.serialize());
        assertEquals(table, new Table.Builder()
                .withAlignments(Table.Alignment.RIGHT, Table.Alignment.LEFT)
                .withRowLimit(1)
                .addRow("Index", "Random")
                .addRow(1, new Text.Bold("8"))
                .addRow(2, 2)
                .build());
        assertTrue(table.serialize().contains("**8**"));
    }

    /** Checks default table alignment and zero-row limits. */
    @Test
    void tableDefaultsAndCenterAlignmentTest() {
        Table table = new Table.Builder().withAlignments(Table.Alignment.CENTER)
                .addRow("A").addRow("b").build();
        assertEquals("|  A  |\n| :-: |\n|  b  |", table.serialize());
        assertEquals("| header |\n| :----- |",
                new Table.Builder().addRow("header").withRowLimit(0).build().serialize());
    }

    /** Checks that invalid levels, rows, limits, and alignments are rejected. */
    @Test
    void invalidArgumentsTest() {
        assertThrows(IllegalArgumentException.class, () -> new Heading(0, "invalid"));
        assertThrows(IllegalArgumentException.class, () -> new Heading(7, "invalid"));
        assertThrows(NullPointerException.class, () -> new Text(null));
        assertThrows(IllegalArgumentException.class, () -> new Table.Builder().withRowLimit(-1));
        assertThrows(NullPointerException.class,
                () -> new Table.Builder().withAlignments((Table.Alignment) null));
        assertThrows(IllegalArgumentException.class,
                () -> new Table.Builder().addRow("a", "b").addRow("one cell"));
        assertThrows(IllegalStateException.class, () -> new Table.Builder().build());
        assertThrows(IllegalStateException.class,
                () -> new Table.Builder().addRow("a")
                        .withAlignments(Table.Alignment.LEFT, Table.Alignment.RIGHT).build());
    }
}
