package de.uni_passau.fim.se2.sa.readability;

import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class ReadabilityAnalysisMainTest {

    @Test
    void testNoSubcommand() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        int exitCode = new CommandLine(new ReadabilityAnalysisMain()).execute();
        System.setOut(System.out);
        assertEquals(0, exitCode);
        assertTrue(out.toString().contains("Subcommand needed"));
    }

    @Test
    void testPreprocessSubcommandInvoked() {
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        System.setErr(new PrintStream(err));
        int exitCode = new CommandLine(new ReadabilityAnalysisMain()).execute("preprocess");
        System.setErr(System.err);
        assertNotEquals(0, exitCode);
        String output = err.toString();
        assertTrue(output.contains("Missing") || output.contains("Usage") || output.contains("required"));
    }

    @Test
    void testClassifySubcommandInvoked() {
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        System.setErr(new PrintStream(err));
        int exitCode = new CommandLine(new ReadabilityAnalysisMain()).execute("classify");
        System.setErr(System.err);
        assertNotEquals(0, exitCode);
        String output = err.toString();
        assertTrue(output.contains("Missing") || output.contains("Usage") || output.contains("required"));
    }
}
