package blackjack.gui;

import java.nio.file.Path;

/**
 * All questions and messages that interrupt the user. The application uses real
 * dialogs (SwingPrompts); the GUI tests use an implementation with prepared answers.
 */
public interface Prompts {
    enum SaveChoice {
        SAVE, DISCARD, CANCEL
    }

    void showError(String message);

    boolean confirm(String question);

    /** Asks what to do with unsaved changes. */
    SaveChoice askAboutUnsavedChanges();

    /** Returns null if the user cancels. */
    Path chooseFileToOpen();

    /** Returns null if the user cancels. */
    Path chooseFileToSave();
}
