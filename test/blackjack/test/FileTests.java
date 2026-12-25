package blackjack.test;

import static blackjack.test.Fixtures.lastRound;
import static blackjack.test.Fixtures.session;
import static blackjack.test.Fixtures.temporaryFolder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import blackjack.io.SaveFormatException;
import blackjack.io.SessionFile;
import blackjack.io.SessionWriter;
import blackjack.logic.GameSession;

/** Tests of the io package. */
class FileTests {
    private static final String SPECIAL_NAME = "\u015eule | \\p \"\u00c7\"";

    private final TestRunner runner;
    private final SessionFile sessionFile = new SessionFile();

    FileTests(TestRunner runner) {
        this.runner = runner;
    }

    void runAll() throws IOException {
        testSaveAndReload();
        testUnfinishedRound();
        testMissingFile();
        testMalformedFiles();
        testFailedSave();
    }

    /** One round by Ada (blackjack) and one by a player with special characters (win). */
    private GameSession playedSession() {
        GameSession session = session("AS 9H KS 5H 10S 10H 9S 8H");
        session.addPlayer(SPECIAL_NAME);
        session.deal(50);
        session.selectPlayer("P002");
        session.deal(50);
        session.stand();
        return session;
    }

    private void testSaveAndReload() throws IOException {
        GameSession session = playedSession();
        Path file = temporaryFolder().resolve("test.bjsave");
        sessionFile.save(session, file);
        GameSession loaded = sessionFile.load(file);
        boolean same = new SessionWriter().write(session).equals(new SessionWriter().write(loaded));
        runner.check("F01", "Save and reload", "Two players, one named " + SPECIAL_NAME + ", and two rounds",
                "same content: true, " + SPECIAL_NAME + ", 2 rounds",
                "same content: " + same + ", " + loaded.getPlayers().get(1).getName() + ", "
                        + loaded.getRounds().size() + " rounds");
    }

    private void testUnfinishedRound() throws IOException {
        GameSession session = session("8S 10H 8D 9H 3S KD 10C");
        session.deal(100);
        session.split();
        session.hit();
        Path file = temporaryFolder().resolve("round.bjsave");
        sessionFile.save(session, file);
        GameSession loaded = sessionFile.load(file);
        session.stand();
        loaded.stand();
        runner.check("F02", "Continue a saved round", "8 8 split, first hand finished; save, reload, stand in both",
                "Win / Lose, net 0, balance 1000; Win / Lose, net 0, balance 1000",
                lastRound(session) + "; " + lastRound(loaded));
    }

    private void testMissingFile() throws IOException {
        String actual;
        try {
            sessionFile.load(temporaryFolder().resolve("nothing.bjsave"));
            actual = "loaded";
        } catch (NoSuchFileException e) {
            actual = "rejected";
        }
        runner.check("F03", "Missing file", "Load a file that does not exist", "rejected", actual);
    }

    private void testMalformedFiles() throws IOException {
        List<String> lines = new SessionWriter().write(playedSession());
        String valid = String.join("\n", lines);
        String[] files = {
            "",
            "Hello\nWorld",
            valid.replace("BLACKJACK-SAVE|1", "BLACKJACK-SAVE|2"),
            valid.substring(0, valid.length() / 2),
            valid.replaceFirst("ROUND\\|R0002.*\n", ""),
            valid.replace("DECK|", "DECK|1X "),
            valid.replace("DECK|", "DECK|2C 2C "),
            valid.replace("ROUND|R0002|P002", "ROUND|R0002|P009"),
            valid.replace("PLAYER|P002", "PLAYER|P001"),
            valid.replace("Ada|1075", "Ada|many"),
            valid.replace("Ada|1075", "Ada|-5"),
            valid.replace("DEALER|S17", "DEALER|S99"),
        };
        int rejected = 0;
        for (String text : files) {
            Path file = temporaryFolder().resolve("bad.bjsave");
            Files.write(file, text.getBytes(StandardCharsets.UTF_8));
            try {
                sessionFile.load(file);
            } catch (SaveFormatException e) {
                rejected++;
            }
        }
        runner.check("F04", "Malformed files", "Empty, other text, version 2, cut off, one round missing, bad card, "
                        + "card twice, unknown player, duplicate id, text as points, negative points, unknown policy",
                "12 of 12 rejected", rejected + " of " + files.length + " rejected");
    }

    private void testFailedSave() throws IOException {
        Path folder = temporaryFolder();
        Path target = folder.resolve("blocked.bjsave");
        Files.createDirectories(target.resolve("child"));
        GameSession session = playedSession();
        String actual;
        try {
            sessionFile.save(session, target);
            actual = "saved";
        } catch (IOException e) {
            actual = "error";
        }
        runner.check("F05", "Failed save", "The target name belongs to a folder that is not empty",
                "error, unsaved changes: true, 1 file in the folder",
                actual + ", unsaved changes: " + session.isModified() + ", " + folder.toFile().list().length
                        + " file in the folder");
    }
}
