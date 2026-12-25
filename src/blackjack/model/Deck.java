package blackjack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** A deck of 52 playing cards. */
public class Deck {
    /**
     * A new round needs at least half of the deck. One round uses at most 86 points: two
     * player hands with up to 30 points and the dealer with up to 26. Even the 26 lowest
     * cards are worth 98 points, so the deck cannot run out during a round.
     */
    public static final int MIN_CARDS_FOR_ROUND = 26;

    private final Random random;
    /** The next card to deal is the last element. */
    private final List<Card> cards = new ArrayList<>();

    public Deck(Random random) {
        this.random = random;
        shuffle();
    }

    /** Creates a deck with a known order (first element is dealt first): save files and tests. */
    public Deck(Random random, List<Card> dealingOrder) {
        this.random = random;
        cards.addAll(dealingOrder);
        Collections.reverse(cards);
    }

    /** Puts all used cards back into the deck and shuffles it. */
    public final void shuffle() {
        cards.clear();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(rank, suit));
            }
        }
        Collections.shuffle(cards, random);
    }

    public Card dealCard() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("No cards are left in the deck.");
        }
        return cards.remove(cards.size() - 1);
    }

    public int cardsLeft() {
        return cards.size();
    }

    /** A copy of the undealt cards, next card first. */
    public List<Card> getDealingOrder() {
        List<Card> order = new ArrayList<>(cards);
        Collections.reverse(order);
        return order;
    }
}
