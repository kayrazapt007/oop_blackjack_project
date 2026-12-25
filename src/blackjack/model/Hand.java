package blackjack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A hand of cards on the table. The cards and their total are shared by every
 * hand; when a hand may take a card and which cards are face up depends on
 * whose hand it is, so the subclasses decide that.
 */
public abstract class Hand {
    public static final int TARGET = 21;

    private final List<Card> cards = new ArrayList<>();
    private final HandValueRule valueRule;

    protected Hand(HandValueRule valueRule) {
        this.valueRule = Objects.requireNonNull(valueRule, "valueRule");
    }

    /** The name shown next to the hand. */
    public abstract String getTitle();

    /** True while the rules allow this hand to receive another card. */
    public abstract boolean canTakeCard();

    /** True if the card at this position lies face up. */
    public abstract boolean isCardVisible(int index);

    /** Adds a card, or throws without changing the hand if it is already complete. */
    public final void addCard(Card card) {
        Objects.requireNonNull(card, "card");
        if (!canTakeCard()) {
            throw new IllegalStateException(getTitle() + " cannot take another card.");
        }
        cards.add(card);
    }

    /** Used by PlayerHand when a pair is split. */
    final Card removeLastCard() {
        return cards.remove(cards.size() - 1);
    }

    /** A read-only view: callers cannot add or remove cards through it. */
    public final List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public final int size() {
        return cards.size();
    }

    public final HandValue getValue() {
        return valueRule.evaluate(cards);
    }

    public final int getTotal() {
        return getValue().getTotal();
    }

    public final boolean isBust() {
        return getTotal() > TARGET;
    }

    /** An ace and a ten-point card as the first two cards. */
    public boolean isBlackjack() {
        return cards.size() == 2 && getTotal() == TARGET;
    }

    public final List<Card> getVisibleCards() {
        List<Card> visible = new ArrayList<>();
        for (int i = 0; i < cards.size(); i++) {
            if (isCardVisible(i)) {
                visible.add(cards.get(i));
            }
        }
        return visible;
    }

    /** Text for the screen. It only uses face-up cards, so it never reveals the hole card. */
    public final String describeTotal() {
        List<Card> visible = getVisibleCards();
        if (visible.isEmpty()) {
            return "";
        }
        HandValue value = valueRule.evaluate(visible);
        if (visible.size() < cards.size()) {
            return "Showing " + value.getTotal();
        }
        if (isBlackjack()) {
            return "Blackjack";
        }
        if (isBust()) {
            return "Bust: " + value.getTotal();
        }
        return (value.isSoft() ? "Soft total: " : "Total: ") + value.getTotal();
    }
}
