package blackjack.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;

import blackjack.io.SessionFile;
import blackjack.logic.GameSession;

/** The main window: it owns the session, the tabs and the file commands. */
public class MainFrame extends JFrame {
    private final Prompts prompts;
    private final SessionFile sessionFile = new SessionFile();
    private final List<SessionPanel> panels = new ArrayList<>();
    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel status = new JLabel(" ");
    private final RulesPanel rulesPanel;
    private final JMenuItem newItem = new JMenuItem("New session");
    private final JMenuItem openItem = new JMenuItem("Open...");
    private final JMenuItem saveItem = new JMenuItem("Save");
    private final JMenuItem saveAsItem = new JMenuItem("Save as...");
    private final JMenuItem exitItem = new JMenuItem("Exit");

    private GameSession session = new GameSession();
    /** The file used by "Save"; null if the user has to choose one. */
    private Path currentFile;

    public MainFrame(Prompts prompts) {
        super("Blackjack");
        this.prompts = prompts;
        rulesPanel = new RulesPanel(this);
        addTab("Game", new GamePanel(this));
        addTab("Practice", new PracticePanel(this));
        addTab("Players", new PlayersPanel(this));
        addTab("History", new HistoryPanel(this));
        addTab("Settings", new SettingsPanel(this));
        addTab("Rules", rulesPanel);

        JLabel header = new JLabel("BLACKJACK \u2022 VIRTUAL POINTS");
        header.setFont(Theme.font(Font.BOLD, 17));
        header.setForeground(Color.WHITE);
        header.setBackground(Theme.HEADER);
        header.setOpaque(true);
        header.setBorder(Theme.padding(12));
        status.setName("status");
        status.setBorder(Theme.padding(8));
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        setJMenuBar(createMenuBar());

        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new CloseHandler());
        setMinimumSize(new Dimension(700, 480));
        setSize(1000, 700);
        setLocationRelativeTo(null);
        refreshAll();
    }

    private void addTab(String title, SessionPanel panel) {
        panels.add(panel);
        tabs.addTab(title, panel);
    }

    private JMenuBar createMenuBar() {
        MenuHandler handler = new MenuHandler();
        JMenu file = new JMenu("File");
        for (JMenuItem item : new JMenuItem[] {newItem, openItem, saveItem, saveAsItem, exitItem}) {
            item.addActionListener(handler);
            file.add(item);
        }
        JMenuBar bar = new JMenuBar();
        bar.add(file);
        return bar;
    }

    private class MenuHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent event) {
            if (event.getSource() == newItem) {
                newSession();
            } else if (event.getSource() == openItem) {
                open();
            } else if (event.getSource() == saveItem) {
                save();
            } else if (event.getSource() == saveAsItem) {
                saveAs();
            } else {
                exit();
            }
        }
    }

    private class CloseHandler extends WindowAdapter {
        @Override
        public void windowClosing(WindowEvent event) {
            exit();
        }
    }

    // ----- used by the tabs -----

    GameSession getSession() {
        return session;
    }

    Prompts getPrompts() {
        return prompts;
    }

    /** Called after every successful change: shows the message and refreshes all tabs. */
    void showSuccess(String message) {
        status.setText(message);
        refreshAll();
    }

    /** Shows a message when nothing has changed, for example after a canceled deletion. */
    void showStatus(String message) {
        status.setText(message);
    }

    void showError(String message) {
        status.setText(message);
        prompts.showError(message);
    }

    void showRules() {
        tabs.setSelectedComponent(rulesPanel);
    }

    private void refreshAll() {
        for (SessionPanel panel : panels) {
            panel.refresh();
        }
        String name = currentFile == null ? "not saved yet" : currentFile.getFileName().toString();
        setTitle("Blackjack - " + name + (session.isModified() ? " *" : ""));
    }

    // ----- file commands -----

    /** Opens the usual file when the program starts. It is normal that it does not exist yet. */
    public void openAtStart(Path path) {
        if (Files.exists(path)) {
            load(path);
        } else {
            currentFile = path;
            showSuccess("No saved session yet. Add a player on the Players tab to start.");
        }
    }

    void newSession() {
        if (mayReplaceSession()) {
            session = new GameSession();
            currentFile = null;
            showSuccess("New session started.");
        }
    }

    private void open() {
        if (mayReplaceSession()) {
            Path path = prompts.chooseFileToOpen();
            if (path != null) {
                load(path);
            }
        }
    }

    /** The session is only replaced after the whole file has been read and checked. */
    private void load(Path path) {
        try {
            session = sessionFile.load(path);
            currentFile = path;
            showSuccess("Opened " + path.getFileName() + ".");
        } catch (IOException e) {
            showError("Could not open " + path.getFileName() + ". " + e.getMessage());
        }
    }

    /** Returns true if the session has been written. */
    boolean save() {
        return currentFile == null ? saveAs() : write(currentFile);
    }

    private boolean saveAs() {
        Path path = prompts.chooseFileToSave();
        if (path == null) {
            return false;
        }
        if (Files.exists(path) && !prompts.confirm(path.getFileName() + " already exists. Replace it?")) {
            return false;
        }
        return write(path);
    }

    private boolean write(Path path) {
        try {
            sessionFile.save(session, path);
        } catch (IOException e) {
            showError("Could not save " + path.getFileName() + ". Check the folder and your permissions.");
            return false;
        }
        currentFile = path;
        showSuccess("Saved " + path.getFileName() + ".");
        return true;
    }

    /** Asks about unsaved changes. Returns false if the user cancels or saving fails. */
    private boolean mayReplaceSession() {
        if (!session.isModified()) {
            return true;
        }
        switch (prompts.askAboutUnsavedChanges()) {
            case SAVE:
                return save();
            case DISCARD:
                return true;
            default:
                return false;
        }
    }

    private void exit() {
        if (mayReplaceSession()) {
            dispose();
        }
    }
}
