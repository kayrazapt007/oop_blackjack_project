package blackjack.gui;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import blackjack.model.Hand;
import blackjack.model.HandSummary;

/**
 * The green table. It draws dealer and player hands through the common type Hand:
 * each hand itself decides which of its cards are face up and what its total text says.
 */
class TablePanel extends JPanel {
    private static final int MARGIN = 24;

    private final CardPainter painter = new CardPainter();
    /** The dealer's hand first, then the player's hands; empty before the first round. */
    private final List<Hand> hands = new ArrayList<>();
    private final List<HandSummary> results = new ArrayList<>();
    private int activeIndex;
    private String footer = "";

    TablePanel() {
        setBackground(Theme.BACKGROUND);
        setPreferredSize(new Dimension(660, 470));
    }

    /**
     * @param newActiveIndex the highlighted player hand or -1
     * @param newResults     one result per player hand, or an empty list
     */
    void showHands(Hand dealerHand, List<? extends Hand> playerHands, int newActiveIndex,
                   List<HandSummary> newResults) {
        hands.clear();
        hands.add(dealerHand);
        hands.addAll(playerHands);
        activeIndex = newActiveIndex;
        results.clear();
        results.addAll(newResults);
        repaint();
    }

    void clear() {
        hands.clear();
        repaint();
    }

    /** Small text at the bottom, used for the table rules. */
    void setFooter(String newFooter) {
        footer = newFooter;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Theme.TABLE);
        g.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
        g.setColor(Theme.TABLE_TEXT);
        g.setFont(Theme.font(Font.PLAIN, 12));
        g.drawString(footer, MARGIN, getHeight() - 14);
        if (!hands.isEmpty()) {
            paintHands(g);
        }
    }

    /** The dealer's hand fills the upper half, the player's hands share the lower half. */
    private void paintHands(Graphics g) {
        int rowHeight = (getHeight() - 40) / 2;
        int columnWidth = (getWidth() - 2 * MARGIN) / (hands.size() - 1);
        int cardWidth = Math.max(24, Math.min(Math.min((rowHeight - 76) * 5 / 7, columnWidth * 2 / 5), 120));
        paintHand(g, hands.get(0), "", MARGIN, 14, getWidth() - 2 * MARGIN, cardWidth, false);
        for (int i = 1; i < hands.size(); i++) {
            String number = hands.size() > 2 ? " (hand " + i + ")" : "";
            String result = "";
            if (!results.isEmpty()) {
                HandSummary summary = results.get(i - 1);
                result = summary.getResult().getLabel() + ", " + formatNet(summary.getNet());
            }
            int x = MARGIN + (i - 1) * columnWidth;
            int y = 14 + rowHeight;
            paintHand(g, hands.get(i), number, x, y, columnWidth - 12, cardWidth, i - 1 == activeIndex);
            g.setColor(Theme.HIGHLIGHT);
            g.setFont(Theme.font(Font.BOLD, 15));
            g.drawString(result, x, y + 44 + CardPainter.getHeight(cardWidth) + 20);
        }
    }

    private void paintHand(Graphics g, Hand hand, String number, int x, int y, int width, int cardWidth,
                           boolean active) {
        g.setColor(active ? Theme.HIGHLIGHT : Theme.TABLE_TEXT);
        g.setFont(Theme.font(Font.BOLD, 15));
        g.drawString(hand.getTitle() + number, x, y + 16);
        g.setFont(Theme.font(Font.PLAIN, 14));
        g.drawString(hand.describeTotal(), x, y + 35);

        // Many cards overlap, so that they fit into the width.
        int step = cardWidth + 10;
        if (hand.size() > 1) {
            step = Math.min(step, (width - cardWidth) / (hand.size() - 1));
        }
        for (int i = 0; i < hand.size(); i++) {
            if (hand.isCardVisible(i)) {
                painter.paintFace(g, hand.getCards().get(i), x + i * step, y + 44, cardWidth);
            } else {
                painter.paintBack(g, x + i * step, y + 44, cardWidth);
            }
        }
    }

    static String formatNet(int net) {
        return net > 0 ? "+" + net : String.valueOf(net);
    }
}
