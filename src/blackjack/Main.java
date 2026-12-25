package blackjack;

import java.nio.file.Path;

import javax.swing.SwingUtilities;

import blackjack.gui.MainFrame;
import blackjack.gui.SwingPrompts;
import blackjack.io.SessionFile;

/** Starts the application. An optional argument names the save file to open. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        Path path = args.length > 0 ? Path.of(args[0]) : SessionFile.getDefaultPath();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MainFrame frame = new MainFrame(new SwingPrompts());
                frame.setVisible(true);
                frame.openAtStart(path);
            }
        });
    }
}
