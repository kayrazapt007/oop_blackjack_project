package blackjack.gui;

import java.awt.LayoutManager;

import javax.swing.JPanel;

import blackjack.logic.GameSession;

/** Base class of all tabs. The main frame calls refresh() on every tab after each change. */
abstract class SessionPanel extends JPanel {
    private final MainFrame frame;

    SessionPanel(MainFrame frame, LayoutManager layout) {
        super(layout);
        this.frame = frame;
        setBackground(Theme.BACKGROUND);
        setBorder(Theme.padding(14));
    }

    /** Shows the current state of the session. */
    abstract void refresh();

    /** Always asks the frame, because opening a file replaces the session. */
    protected final GameSession getSession() {
        return frame.getSession();
    }

    protected final MainFrame getFrame() {
        return frame;
    }
}
