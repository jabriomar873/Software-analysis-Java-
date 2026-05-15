package de.uni_passau.fim.se2.sa.readability;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ReadabilityAnalysisMainTest {

    private static final Path classifyDir;

    static {
        try {
            classifyDir = Files.createTempDirectory("ramt-classify");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @AfterAll
    static void cleanup() throws IOException {
        if (Files.exists(classifyDir)) {
            try {
                Files.walk(classifyDir)
                    .sorted(java.util.Comparator.reverseOrder())
                    .forEach(p -> { try { Files.deleteIfExists(p); } catch (IOException e) {} });
            } catch (IOException e) {}
        }
    }

    @TempDir
    Path tempDir;

    @Test
    void testPreprocessSubcommand() throws IOException {
        Path sourceDir = Files.createDirectory(tempDir.resolve("snippets"));
        Files.writeString(sourceDir.resolve("1.jsnp"), "int x = 10;");

        Path truthPath = tempDir.resolve("truth.csv");
        StringBuilder sb = new StringBuilder();
        sb.append("Rater,Snippet1").append(System.lineSeparator());
        sb.append("Mean,4.0").append(System.lineSeparator());
        Files.writeString(truthPath, sb.toString());

        Path targetPath = tempDir.resolve("output.csv");

        String[] args = {
            "preprocess",
            "-s", sourceDir.toString(),
            "-g", truthPath.toString(),
            "-t", targetPath.toString(),
            "LINES"
        };

        int exitCode = new CommandLine(new ReadabilityAnalysisMain()).execute(args);
        assertEquals(0, exitCode);
        assertTrue(Files.exists(targetPath));
    }

    @Test
    void testClassifySubcommand() throws IOException {
        Path csvPath = classifyDir.resolve("data.csv");
        StringBuilder sb = new StringBuilder();
        sb.append("File,Feature1,Truth").append(System.lineSeparator());
        for (int i = 1; i <= 10; i++) {
            sb.append(i).append(".jsnp,")
              .append(String.format("%.1f", i * 0.5)).append(",")
              .append(i % 2 == 0 ? "Y" : "N")
              .append(System.lineSeparator());
        }
        Files.writeString(csvPath, sb.toString());

        String[] args = {
            "classify",
            "-d", csvPath.toString()
        };

        int exitCode = new CommandLine(new ReadabilityAnalysisMain()).execute(args);
        assertEquals(0, exitCode);
    }

    @Test
    void testNoSubcommandShowsHelp() {
        String[] args = {};
        int exitCode = new CommandLine(new ReadabilityAnalysisMain()).execute(args);
        assertEquals(0, exitCode);
    }

    @Test
    void testPreprocessMissingArgsShowsError() {
        String[] args = {"preprocess"};
        int exitCode = new CommandLine(new ReadabilityAnalysisMain()).execute(args);
        assertNotEquals(0, exitCode);
    }

    @Test
    void testPreprocessInvalidSourceDirectory() throws IOException {
        String[] args = {
            "preprocess",
            "-s", tempDir.resolve("nonexistent").toString(),
            "-g", tempDir.resolve("dummy.csv").toString(),
            "-t", tempDir.resolve("out.csv").toString(),
            "LINES"
        };
        int exitCode = new CommandLine(new ReadabilityAnalysisMain()).execute(args);
        assertNotEquals(0, exitCode);
    }

    @Test
    void testPreprocessTargetNotCsv() throws IOException {
        Path sourceDir = Files.createDirectory(tempDir.resolve("snippets2"));
        Files.writeString(sourceDir.resolve("1.jsnp"), "int x = 10;");

        String[] args = {
            "preprocess",
            "-s", sourceDir.toString(),
            "-g", tempDir.resolve("dummy.txt").toString(),
            "-t", tempDir.resolve("out.txt").toString(),
            "LINES"
        };
        int exitCode = new CommandLine(new ReadabilityAnalysisMain()).execute(args);
        assertNotEquals(0, exitCode);
    }

    @Test
    void testPreprocessAllFeatures() throws IOException {
        Path sourceDir = Files.createDirectory(tempDir.resolve("snippets4"));
        Files.writeString(sourceDir.resolve("1.jsnp"), "int x = 10;");

        Path truthPath = tempDir.resolve("truth4.csv");
        StringBuilder sb = new StringBuilder();
        sb.append("Rater,Snippet1").append(System.lineSeparator());
        sb.append("Mean,4.0").append(System.lineSeparator());
        Files.writeString(truthPath, sb.toString());

        Path targetPath = tempDir.resolve("output4.csv");

        String[] args = {
            "preprocess",
            "-s", sourceDir.toString(),
            "-g", truthPath.toString(),
            "-t", targetPath.toString(),
            "LINES", "TOKEN_ENTROPY", "H_VOLUME", "CYCLOMATIC_COMPLEXITY"
        };

        int exitCode = new CommandLine(new ReadabilityAnalysisMain()).execute(args);
        assertEquals(0, exitCode);
        assertTrue(Files.exists(targetPath));
    }

    @Test
    void testClassifyInvalidDataFile() {
        String[] args = {
            "classify",
            "-d", tempDir.resolve("nonexistent.csv").toString()
        };
        int exitCode = new CommandLine(new ReadabilityAnalysisMain()).execute(args);
        assertNotEquals(0, exitCode);
    }
}
