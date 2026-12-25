package blackjack.gui;

import java.nio.file.Path;

/** The second implementation of Prompts: answers at once and remembers the last error. */
class ScriptedPrompts implements Prompts {
    boolean confirmAnswer = true;
    SaveChoice saveAnswer = SaveChoice.CANCEL;
    Path fileAnswer;
    private String lastError = "none";

    @Override
    public void showError(String message) {
        lastError = message;
    }

    @Override
    public boolean confirm(String question) {
        return confirmAnswer;
    }

    @Override
    public SaveChoice askAboutUnsavedChanges() {
        return saveAnswer;
    }

    @Override
    public Path chooseFileToOpen() {
        return fileAnswer;
    }

    @Override
    public Path chooseFileToSave() {
        return fileAnswer;
    }

    /** Returns the last error and forgets it. */
    String takeError() {
        String error = lastError;
        lastError = "none";
        return error;
    }
}
