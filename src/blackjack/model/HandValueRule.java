package blackjack.model;

import java.util.List;

/** Strategy that turns a list of cards into a total. */
public interface HandValueRule {
    HandValue evaluate(List<Card> cards);
}
