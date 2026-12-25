package blackjack.model;

import java.util.List;

/**
 * Counts every ace as 1. This is the lowest possible total of a hand, so the practice
 * mode uses it to find out which cards would bust the hand.
 */
public class HardTotalRule implements HandValueRule {
    @Override
    public HandValue evaluate(List<Card> cards) {
        int total = 0;
        for (Card card : cards) {
            total += card.getPoints();
        }
        return new HandValue(total, false);
    }
}
