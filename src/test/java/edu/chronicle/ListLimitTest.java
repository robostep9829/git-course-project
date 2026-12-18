package edu.chronicle;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListLimitTest {
    @TempDir Path directory;

    private String previousFileProperty;
    private PrintStream previousOut;
    private ByteArrayOutputStream output;

    @BeforeEach
    void setUp() {
        previousFileProperty = System.getProperty("chronicle.file");
        System.setProperty("chronicle.file", directory.resolve("journal.txt").toString());
        previousOut = System.out;
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void tearDown() {
        System.setOut(previousOut);
        if (previousFileProperty == null) {
            System.clearProperty("chronicle.file");
        } else {
            System.setProperty("chronicle.file", previousFileProperty);
        }
    }

    private List<String> listWithLimit(String... args) throws Exception {
        ChronicleCli.run(args);
        return output.toString(StandardCharsets.UTF_8).lines().collect(Collectors.toList());
    }

    @Test
    void emptyJournalPrintsNothing() throws Exception {
        assertTrue(listWithLimit("list", "--limit", "5").isEmpty());
    }

    @Test
    void excessiveLimitPrintsAllEntries() throws Exception {
        List<String> lines = List.of("first", "second", "third");
        Files.write(directory.resolve("journal.txt"), lines, StandardCharsets.UTF_8);

        assertEquals(lines, listWithLimit("list", "--limit", "10"));
    }

    @Test
    void normalLimitPrintsLastEntries() throws Exception {
        Files.write(directory.resolve("journal.txt"),
                List.of("first", "second", "third", "fourth"), StandardCharsets.UTF_8);

        assertEquals(List.of("third", "fourth"), listWithLimit("list", "--limit", "2"));
    }
}
