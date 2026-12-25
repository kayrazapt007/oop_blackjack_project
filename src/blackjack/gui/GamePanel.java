package blackjack.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import blackjack.logic.BlackjackGame;
import blackjack.logic.GamePhase;
import blackjack.model.GameRuleException;
import blackjack.model.HandSummary;
import blackjack.model.PlayerHand;
import blackjack.model.PlayerProfile;

/** The table with the controls for playing rounds. */
class GamePanel extends SessionPanel {
    private final TablePanel table = new TablePanel();
    private final JLabel message = new JLabel();
    private final JLabel playerLabel = new JLabel();
    private final JLabel balanceLabel = new JLabel();
    private final JTextField betField = new JTextField("50");
    private final JButton dealButton;
    private final JButton hitButton;
    private final JButton standButton;
    private final JButton doubleButton;
    private final JButton splitButton;
    private final JButton newButton;
    private final JButton saveButton;
    private final JButton rulesButton;

    GamePanel(MainFrame frame) {
        super(frame, new BorderLayout(14, 10));
        PlayHandler playHandler = new PlayHandler();
        dealButton = Theme.button("Deal", "deal", playHandler);
        hitButton = Theme.button("Hit", "hit", playHandler);
        standButton = Theme.button("Stand", "stand", playHandler);
        doubleButton = Theme.button("Double", "double", playHandler);
        splitButton = Theme.button("Split", "split", playHandler);
        SessionHandler sessionHandler = new SessionHandler();
        newButton = Theme.button("New session", "newSession", sessionHandler);
        saveButton = Theme.button("Save", "save", sessionHandler);
        rulesButton = Theme.button("Rules and help", "rules", sessionHandler);

        message.setName("message");
        message.setFont(Theme.font(Font.BOLD, 16));
        betField.setName("bet");
        balanceLabel.setName("balance");
        balanceLabel.setFont(Theme.font(Font.BOLD, 20));

        add(message, BorderLayout.NORTH);
        add(table, BorderLayout.CENTER);
        add(createControls(), BorderLayout.EAST);
    }

    /** The scroll pane keeps every control reachable in a small window. */
    private JScrollPane createControls() {
        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBackground(Color.WHITE);
        controls.setBorder(Theme.padding(12));
        controls.add(Theme.heading("Player"), Theme.cell(0, 0, 2));
        controls.add(playerLabel, Theme.cell(0, 1, 2));
        controls.add(balanceLabel, Theme.cell(0, 2, 2));
        controls.add(new JLabel("Bet (" + BlackjackGame.MIN_BET + "\u2013" + BlackjackGame.MAX_BET + "):"),
                Theme.cell(0, 3, 1));
        controls.add(betField, Theme.cell(1, 3, 1));
        controls.add(dealButton, Theme.cell(0, 4, 2));
        controls.add(Theme.heading("Your move"), Theme.cell(0, 5, 2));
        controls.add(hitButton, Theme.cell(0, 6, 1));
        controls.add(standButton, Theme.cell(1, 6, 1));
        controls.add(doubleButton, Theme.cell(0, 7, 1));
        controls.add(splitButton, Theme.cell(1, 7, 1));
        controls.add(Theme.heading("Session"), Theme.cell(0, 8, 2));
        controls.add(newButton, Theme.cell(0, 9, 2));
        controls.add(saveButton, Theme.cell(0, 10, 2));
        controls.add(rulesButton, Theme.cell(0, 11, 2));
        GridBagConstraints filler = Theme.cell(0, 12, 2);
        filler.weighty = 1;
        controls.add(new JLabel(), filler);

        JScrollPane scrollPane = new JScrollPane(controls,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setPreferredSize(new Dimension(260, 400));
        return scrollPane;
    }

    /** Handles the buttons that play a round. The rules themselves are in the logic package. */
    private class PlayHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent event) {
            Object source = event.getSource();
            try {
                if (source == dealButton) {
                    getSession().deal(readBet());
                    getFrame().showSuccess("Cards dealt.");
                } else if (source == hitButton) {
                    getSession().hit();
                    getFrame().showSuccess("You took a card.");
                } else if (source == standButton) {
                    getSession().stand();
                    getFrame().showSuccess("You stand.");
                } else if (source == doubleButton) {
                    getSession().doubleDown();
                    getFrame().showSuccess("You doubled your bet.");
                } else if (source == splitButton) {
                    getSession().split();
                    getFrame().showSuccess("You split the pair.");
                }
            } catch (GameRuleException e) {
                getFrame().showError(e.getMessage());
            }
        }
    }

    private class SessionHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent event) {
            if (event.getSource() == newButton) {
                getFrame().newSession();
            } else if (event.getSource() == saveButton) {
                getFrame().save();
            } else {
                getFrame().showRules();
            }
        }
    }

    private int readBet() {
        String text = betField.getText().trim();
        if (text.isEmpty()) {
            throw new GameRuleException("Please enter a bet.");
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new GameRuleException("\"" + text + "\" is not a valid whole number.");
        }
    }

    @Override
    void refresh() {
        BlackjackGame game = getSession().getGame();
        boolean playing = getSession().isRoundRunning();
        PlayerProfile player = getSession().getCurrentPlayer();
        playerLabel.setText(player == null ? "Add a player on the Players tab." : player.getName());
        balanceLabel.setText(player == null ? "" : player.getBalance() + " points");

        dealButton.setEnabled(!playing);
        betField.setEnabled(!playing);
        hitButton.setEnabled(playing);
        standButton.setEnabled(playing);
        doubleButton.setEnabled(game.canDouble());
        splitButton.setEnabled(game.canSplit());

        if (game.getPhase() == GamePhase.BETTING) {
            table.clear();
        } else {
            table.showHands(game.getDealerHand(), game.getPlayerHands(),
                    playing ? game.getActiveIndex() : -1, game.getSummaries());
        }
        table.setFooter("Virtual points only \u2022 " + game.getDealerPolicy().getDescription()
                + " \u2022 Blackjack pays 3:2");
        message.setText(createMessage(game));
    }

    private String createMessage(BlackjackGame game) {
        switch (game.getPhase()) {
            case PLAYER_TURN:
                PlayerHand hand = game.getActiveHand();
                return "Your turn: " + hand.getValue() + ", bet " + hand.getBet();
            case ROUND_OVER:
                int net = 0;
                for (HandSummary summary : game.getSummaries()) {
                    net += summary.getNet();
                }
                return "Round over: " + game.getPlayer().getName() + " " + TablePanel.formatNet(net) + " points";
            default:
                return "Enter your bet and press Deal.";
        }
    }
}
