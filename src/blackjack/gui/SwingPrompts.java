package blackjack.gui;

import java.io.File;
import java.nio.file.Path;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import blackjack.io.SessionFile;

/** Shows real dialogs. */
public class SwingPrompts implements Prompts {
    private static final String TITLE = "Blackjack";

    private final JFileChooser chooser = new JFileChooser();

    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(null, message, TITLE, JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public boolean confirm(String question) {
        return JOptionPane.showConfirmDialog(null, question, TITLE, JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    @Override
    public SaveChoice askAboutUnsavedChanges() {
        String[] options = {"Save", "Discard", "Cancel"};
        int answer = JOptionPane.showOptionDialog(null, "There are unsaved changes. Save them first?", TITLE,
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[0]);
        switch (answer) {
            case 0:
                return SaveChoice.SAVE;
            case 1:
                return SaveChoice.DISCARD;
            default:
                return SaveChoice.CANCEL;
        }
    }

    @Override
    public Path chooseFileToOpen() {
        return getChosenFile(chooser.showOpenDialog(null));
    }

    @Override
    public Path chooseFileToSave() {
        chooser.setSelectedFile(new File("session" + SessionFile.EXTENSION));
        return getChosenFile(chooser.showSaveDialog(null));
    }

    private Path getChosenFile(int answer) {
        return answer == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile().toPath() : null;
    }
}
