package blackjack.model;

import java.util.List;

/** The normal blackjack rule: one ace counts as 11 when that does not pass 21. */
public class FlexibleAceRule implements HandValueRule {
    @Override
    public HandValue evaluate(List<Card> cards) {
        int total = 0;
        boolean hasAce = false;
        for (Card card : cards) {
            total += card.getPoints();
            hasAce = hasAce || card.isAce();
        }
        return HandValue.best(total, hasAce);
    }
}
