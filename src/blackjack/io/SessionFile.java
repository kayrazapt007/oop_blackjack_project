package blackjack.io;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

import blackjack.logic.GameSession;

/** Saves and loads complete sessions. */
public class SessionFile {
    public static final String EXTENSION = ".bjsave";

    /** The file that is used when the user has not chosen another one. */
    public static Path getDefaultPath() {
        return Path.of(System.getProperty("user.home"), "BlackjackVirtualPoints", "session" + EXTENSION);
    }

    /** Writes a temporary file first and replaces the old file only after that succeeded. */
    public void save(GameSession session, Path path) throws IOException {
        List<String> lines = new SessionWriter().write(session);
        Path target = path.toAbsolutePath();
        Files.createDirectories(target.getParent());
        Path temporary = Files.createTempFile(target.getParent(), "blackjack", ".tmp");
        try {
            Files.write(temporary, lines, StandardCharsets.UTF_8);
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
        session.markSaved();
    }

    public GameSession load(Path path) throws IOException {
        if (!Files.exists(path)) {
            throw new NoSuchFileException(path.toString(), null, "The file does not exist");
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (CharacterCodingException e) {
            throw new SaveFormatException("The file is not a UTF-8 text file.");
        }
        return new SessionReader().read(lines);
    }
}
