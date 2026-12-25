package blackjack.gui;

import java.awt.Component;
import java.awt.Container;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import blackjack.io.SessionFile;
import blackjack.logic.PracticeHand;
import blackjack.model.Card;
import blackjack.model.StandOnSoft17Policy;
import blackjack.test.Fixtures;
import blackjack.test.TestRunner;

/**
 * Workflow tests with the real window. They fill in the real fields and click the real
 * buttons on the event-dispatch thread; only the dialogs are replaced by ScriptedPrompts.
 */
public class GuiTests {
    private final TestRunner runner;
    private ScriptedPrompts prompts;
    private MainFrame frame;
    private Path folder;

    public GuiTests(TestRunner runner) {
        this.runner = runner;
    }

    public void runAll() throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                try {
                    testFirstStart();
                    testAddPlayers();
                    testInvalidBets();
                    testPlayRound();
                    testLegalMoves();
                    testMissingSelection();
                    testDeletePlayer();
                    testSortedTable();
                    testCloseWithChanges();
                    testOpenMalformedFile();
                    testChangeRules();
                    testSmallWindow();
                    startPractice();
                } catch (IOException e) {
                    throw new IllegalStateException(e);
                }
            }
        });
        // The chances are calculated in the background, so wait outside the event-dispatch thread.
        for (int i = 0; i < 200 && !find("practiceNext").isEnabled(); i++) {
            Thread.sleep(50);
        }
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                finishPractice();
            }
        });
    }

    /** Every test gets its own window and folder. */
    private void openWindow() throws IOException {
        if (frame != null) {
            frame.dispose();
        }
        prompts = new ScriptedPrompts();
        frame = new MainFrame(prompts);
        folder = Fixtures.temporaryFolder();
    }

    private void openWindow(String firstCards) throws IOException {
        openWindow();
        Path file = folder.resolve("prepared.bjsave");
        new SessionFile().save(Fixtures.session(firstCards), file);
        frame.openAtStart(file);
    }

    // ----- tests -----

    private void testFirstStart() throws IOException {
        openWindow();
        frame.openAtStart(folder.resolve("new.bjsave"));
        String status = getLabel("status");
        click("deal");
        runner.check("G01", "First start", "No save file; press Deal without a player",
                "No saved session yet. Add a player on the Players tab to start. / "
                        + "Add a player on the Players tab first.", status + " / " + prompts.takeError());
    }

    private void testAddPlayers() throws IOException {
        openWindow();
        runner.check("G02", "Add players in the form", "Ada, then ada, then an empty name",
                "none / A player named \"Ada\" already exists. / Please enter a player name. / 1 row",
                addPlayer("Ada") + " / " + addPlayer("ada") + " / " + addPlayer("") + " / "
                        + getTable("playerTable").getRowCount() + " row");
    }

    private void testInvalidBets() throws IOException {
        openWindow();
        addPlayer("Ada");
        StringBuilder text = new StringBuilder();
        for (String bet : new String[] {"", "abc", "15"}) {
            ((JTextField) find("bet")).setText(bet);
            click("deal");
            text.append(prompts.takeError()).append(" / ");
        }
        runner.check("G03", "Invalid bets in the text field", "Empty, abc, 15",
                "Please enter a bet. / \"abc\" is not a valid whole number. / "
                        + "The bet must be a multiple of 10. / 1000 points", text + getLabel("balance"));
    }

    private void testPlayRound() throws IOException {
        openWindow("10S 10H 9S 8H");
        click("deal");
        String turn = getLabel("message");
        click("stand");
        JTable history = getTable("historyTable");
        runner.check("G04", "Play a round with the buttons", "Bet 50; 10 9 against 10 8: Deal, Stand",
                "Your turn: 19, bet 50 / Round over: Ada +50 points / 1050 points / history: R0001 Win",
                turn + " / " + getLabel("message") + " / " + getLabel("balance") + " / history: "
                        + history.getValueAt(0, 0) + " " + history.getValueAt(0, 4));
    }

    private void testLegalMoves() throws IOException {
        openWindow("8S 10H 8D 7H 2C");
        String before = getEnabledMoves();
        click("deal");
        String pair = getEnabledMoves();
        click("hit");
        runner.check("G05", "Only legal moves are enabled", "Before Deal; pair 8 8; after Hit",
                "deal / hit stand double split / hit stand", before + " / " + pair + " / " + getEnabledMoves());
    }

    private void testMissingSelection() throws IOException {
        openWindow();
        addPlayer("Ada");
        click("deletePlayer");
        String player = prompts.takeError();
        click("deleteRound");
        runner.check("G06", "Actions without a selection", "Delete player, delete round",
                "Please select a player in the table first. / Please select a round in the table first.",
                player + " / " + prompts.takeError());
    }

    private void testDeletePlayer() throws IOException {
        openWindow();
        addPlayer("Ada");
        getTable("playerTable").setRowSelectionInterval(0, 0);
        prompts.confirmAnswer = false;
        click("deletePlayer");
        String afterNo = getTable("playerTable").getRowCount() + " player, " + getLabel("status");
        prompts.confirmAnswer = true;
        click("deletePlayer");
        runner.check("G07", "Cancel and confirm a deletion", "Delete Ada: answer No, then Yes",
                "No: 1 player, Nothing was deleted. / Yes: 0 players, Ada deleted.",
                "No: " + afterNo + " / Yes: " + getTable("playerTable").getRowCount() + " players, "
                        + getLabel("status"));
    }

    private void testSortedTable() throws IOException {
        openWindow("10S 10H 9S 8H 10D 10C 7D 8C KS JH QS 8D");
        for (int i = 0; i < 3; i++) {
            click("deal");
            click("stand");
        }
        JTable history = getTable("historyTable");
        history.getRowSorter().toggleSortOrder(5);
        Object first = history.getValueAt(0, 0);
        history.setRowSelectionInterval(0, 0);
        click("deleteRound");
        runner.check("G08", "Delete in a sorted table", "Rounds +50, -50, +50; sort by net, delete the first row",
                "first row R0002, left R0001 R0003",
                "first row " + first + ", left " + frame.getSession().getRounds().get(0).getId() + " "
                        + frame.getSession().getRounds().get(1).getId());
    }

    private void testCloseWithChanges() throws IOException {
        openWindow();
        Path file = folder.resolve("close.bjsave");
        frame.openAtStart(file);
        addPlayer("Ada");
        frame.addNotify();
        frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING));
        String afterCancel = "open " + frame.isDisplayable() + ", file " + Files.exists(file);
        prompts.saveAnswer = Prompts.SaveChoice.SAVE;
        frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING));
        runner.check("G09", "Close with unsaved changes", "Close the window: Cancel, then Save",
                "Cancel: open true, file false / Save: open false, file true",
                "Cancel: " + afterCancel + " / Save: open " + frame.isDisplayable() + ", file " + Files.exists(file));
    }

    private void testOpenMalformedFile() throws IOException {
        openWindow();
        addPlayer("Ada");
        Path file = folder.resolve("bad.bjsave");
        Files.write(file, "Hello".getBytes(StandardCharsets.UTF_8));
        prompts.saveAnswer = Prompts.SaveChoice.DISCARD;
        prompts.fileAnswer = file;
        clickMenu("Open...");
        runner.check("G10", "Open a malformed file", "Ada is in the session; open a text file",
                "Could not open bad.bjsave. This is not a supported Blackjack save file. / still Ada",
                prompts.takeError() + " / still " + frame.getSession().getCurrentPlayer().getName());
    }

    private void testChangeRules() throws IOException {
        openWindow("10S 10H 5S 8H");
        click("deal");
        click("applySettings");
        String during = prompts.takeError();
        click("stand");
        JComboBox<?> box = (JComboBox<?>) find("dealerPolicy");
        box.setSelectedIndex(box.getItemCount() - 1);
        String chosen = "New rule: " + box.getSelectedItem();
        click("applySettings");
        runner.check("G11", "Change the dealer policy", "Apply during a round; then choose the last policy and apply",
                "Finish the current round before changing the rules. / true",
                during + " / " + chosen.equals(getLabel("status")));
    }

    private void testSmallWindow() throws IOException {
        openWindow();
        frame.addNotify();
        frame.setSize(frame.getMinimumSize());
        frame.validate();
        String actual = "all buttons can be reached";
        for (String name : new String[] {"deal", "hit", "stand", "double", "split", "save", "rules"}) {
            Component button = find(name);
            JScrollPane pane = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, button);
            if (button.getX() + button.getWidth() > pane.getViewport().getWidth()
                    || pane.getViewport().getHeight() < button.getHeight()) {
                actual = name + " cannot be reached";
            }
        }
        runner.check("G12", "Smallest window", "Resize the window to its minimum size",
                "all buttons can be reached", actual);
    }

    private void startPractice() throws IOException {
        openWindow();
        PracticePanel panel = (PracticePanel) SwingUtilities.getAncestorOfClass(
                PracticePanel.class, find("practiceNext"));
        panel.showQuestion(new PracticeHand(new StandOnSoft17Policy(), Fixtures.cards("6S 5S"),
                Card.fromCode("6H"), new Random(87)));
        click("practiceStand");
    }

    private void finishPractice() {
        String odds = ((JTextArea) find("practiceOdds")).getText();
        runner.check("G13", "Practice with a background calculation", "11 against 6: answer Stand and wait",
                "Not the best move. Better: Double. / chances shown: true",
                getLabel("practiceQuestion") + " / chances shown: " + odds.contains("Win"));
        frame.dispose();
    }

    // ----- helpers -----

    private String addPlayer(String name) {
        ((JTextField) find("playerName")).setText(name);
        click("addPlayer");
        return prompts.takeError();
    }

    private String getEnabledMoves() {
        StringBuilder text = new StringBuilder();
        for (String name : new String[] {"deal", "hit", "stand", "double", "split"}) {
            if (find(name).isEnabled()) {
                text.append(name).append(' ');
            }
        }
        return text.toString().trim();
    }

    private void click(String name) {
        ((AbstractButton) find(name)).doClick(0);
    }

    private void clickMenu(String text) {
        JMenu menu = frame.getJMenuBar().getMenu(0);
        for (int i = 0; i < menu.getItemCount(); i++) {
            JMenuItem item = menu.getItem(i);
            if (item.getText().equals(text)) {
                item.doClick(0);
            }
        }
    }

    private JTable getTable(String name) {
        return (JTable) find(name);
    }

    private String getLabel(String name) {
        return ((JLabel) find(name)).getText();
    }

    private Component find(String name) {
        Component found = find(frame.getContentPane(), name);
        if (found == null) {
            throw new IllegalArgumentException("No component named " + name);
        }
        return found;
    }

    private static Component find(Container container, String name) {
        for (Component child : container.getComponents()) {
            if (name.equals(child.getName())) {
                return child;
            }
            if (child instanceof Container) {
                Component found = find((Container) child, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
