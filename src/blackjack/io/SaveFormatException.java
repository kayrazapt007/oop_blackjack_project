package blackjack.io;

import java.io.IOException;

/** The file could be read, but it is not a valid save file. */
public class SaveFormatException extends IOException {
    private static final long serialVersionUID = 1L;

    public SaveFormatException(String message) {
        super(message);
    }
}
