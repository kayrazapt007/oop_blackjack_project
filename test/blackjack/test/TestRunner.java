package blackjack.test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import blackjack.gui.GuiTests;

/**
 * Runs all tests without an external library. A test passes if the actual text equals the
 * expected text. The optional argument is the file for the result table; the exit code is
 * 1 if a test failed.
 */
public final class TestRunner {
    private final StringBuilder table = new StringBuilder();
    private int count;
    private int passed;

    private TestRunner() {
    }

    public static void main(String[] args) {
        TestRunner runner = new TestRunner();
        try {
            new CoreTests(runner).runAll();
            new FileTests(runner).runAll();
            new GuiTests(runner).runAll();
            Fixtures.deleteTemporaryFolders();
            if (args.length > 0) {
                runner.writeTable(Path.of(args[0]));
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
        System.out.println(runner.getSummary());
        System.exit(runner.passed == runner.count ? 0 : 1);
    }

    /** Records one test case. */
    public void check(String id, String title, String input, String expected, String actual) {
        count++;
        String status = "FAIL";
        if (expected.equals(actual)) {
            passed++;
            status = "PASS";
        }
        System.out.println(status + " " + id + " " + title);
        if (status.equals("FAIL")) {
            System.out.println("     expected: " + expected + "\n     actual:   " + actual);
        }
        table.append("| ").append(id).append(" | ").append(title).append(" | ").append(cell(input)).append(" | ")
                .append(cell(expected)).append(" | ").append(cell(actual)).append(" | ").append(status).append(" |\n");
    }

    private String getSummary() {
        return passed + " of " + count + " tests passed.";
    }

    private void writeTable(Path file) throws IOException {
        String text = "# Test results\n\nJava " + System.getProperty("java.version") + ", "
                + System.getProperty("os.name") + "\n\n"
                + "| ID | Test | Setup and input | Expected result | Actual result | Status |\n"
                + "|---|---|---|---|---|---|\n" + table + "\n" + getSummary() + "\n";
        Files.write(file, text.getBytes(StandardCharsets.UTF_8));
    }

    private static String cell(String text) {
        return text.replace("|", "\\|");
    }
}
