package blackjack.gui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import blackjack.logic.BlackjackGame;

/** The rules of the game, including the selected dealer policy. */
class RulesPanel extends SessionPanel {
    private final JTextArea text = new JTextArea();

    RulesPanel(MainFrame frame) {
        super(frame, new BorderLayout());
        text.setName("rulesText");
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setMargin(new Insets(14, 14, 14, 14));
        text.setFont(Theme.font(Font.PLAIN, 14));
        add(new JScrollPane(text), BorderLayout.CENTER);
    }

    @Override
    void refresh() {
        text.setText("GOAL\n"
                + "Get closer to 21 than the dealer without going over. Number cards count their value, "
                + "J, Q and K count 10, an ace counts 1 or 11. A total with an ace counted as 11 is called soft.\n\n"
                + "A ROUND\n"
                + "1. Bet " + BlackjackGame.MIN_BET + " to " + BlackjackGame.MAX_BET + " virtual points in steps of "
                + BlackjackGame.BET_STEP + " and press Deal.\n"
                + "2. Hit takes a card, Stand ends the hand. At 21 the hand ends by itself.\n"
                + "3. Double doubles the bet of a two-card hand and gives exactly one more card.\n"
                + "4. Split turns two cards of the same rank into two hands with equal bets. A pair can be split "
                + "once. Split aces get one card each, and 21 after a split is not a blackjack.\n"
                + "5. The dealer draws to 16 and stands on hard 17 or more.\n\n"
                + "SOFT 17\n" + getSession().getGame().getDealerPolicy().getDescription()
                + ". The rule can be changed on the Settings tab.\n\n"
                + "PAYOUT\n"
                + "A blackjack (an ace and a ten-point card as the first two cards) pays 3:2 and ends the round "
                + "at once. A normal win pays 1:1. Equal totals are a push and return the bet.\n\n"
                + "SIMPLIFICATIONS\n"
                + "Insurance and surrender are left out. One deck of 52 cards is used. It is shuffled between "
                + "rounds when fewer than half of the cards are left.\n\n"
                + "PRACTICE\n"
                + "Choose the best move for a hand. The program then plays the hand many times with random cards "
                + "and shows how often each move wins. After the first hit it hits again below 12, or below 17 if the "
                + "dealer shows 7 or more or an ace. A soft hand hits again below 18.");
        text.setCaretPosition(0);
    }
}
