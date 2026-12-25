package blackjack.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;

import blackjack.model.Card;

/** Draws one card face or card back at any size. */
class CardPainter {
    private static final Color FACE = new Color(255, 253, 248);
    private static final Color BACK = new Color(63, 112, 153);
    private static final Color EDGE = new Color(159, 176, 168);

    static int getHeight(int width) {
        return width * 7 / 5;
    }

    void paintFace(Graphics g, Card card, int x, int y, int width) {
        paintBlank(g, FACE, x, y, width);
        g.setColor(card.getSuit().isRed() ? Theme.CARD_RED : Theme.TEXT);
        g.setFont(Theme.font(Font.BOLD, width / 4));
        g.drawString(card.getRank().getLabel(), x + width / 12, y + width * 3 / 10);
        String symbol = String.valueOf(card.getSuit().getSymbol());
        g.setFont(Theme.font(Font.PLAIN, width * 3 / 5));
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(symbol, x + (width - metrics.stringWidth(symbol)) / 2,
                y + getHeight(width) / 2 + metrics.getAscent() / 2);
    }

    void paintBack(Graphics g, int x, int y, int width) {
        paintBlank(g, BACK, x, y, width);
        int margin = width / 10;
        g.setColor(Color.WHITE);
        g.drawRoundRect(x + margin, y + margin, width - 2 * margin, getHeight(width) - 2 * margin, margin, margin);
    }

    private void paintBlank(Graphics g, Color color, int x, int y, int width) {
        int arc = width / 7;
        g.setColor(color);
        g.fillRoundRect(x, y, width, getHeight(width), arc, arc);
        g.setColor(EDGE);
        g.drawRoundRect(x, y, width, getHeight(width), arc, arc);
    }
}
