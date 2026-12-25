package blackjack.model;

import java.util.Objects;

/** One immutable playing card. */
public final class Card {
    private final Rank rank;
    private final Suit suit;

    public Card(Rank rank, Suit suit) {
        this.rank = Objects.requireNonNull(rank, "rank");
        this.suit = Objects.requireNonNull(suit, "suit");
    }

    /** Reads a card code such as "AS" (ace of spades) or "10H" (ten of hearts). */
    public static Card fromCode(String code) {
        if (code == null || code.length() < 2) {
            throw new IllegalArgumentException("Invalid card code: " + code);
        }
        int last = code.length() - 1;
        return new Card(Rank.fromLabel(code.substring(0, last)), Suit.fromCode(code.charAt(last)));
    }

    public Rank getRank() {
        return rank;
    }

    public Suit getSuit() {
        return suit;
    }

    public int getPoints() {
        return rank.getPoints();
    }

    public boolean isAce() {
        return rank == Rank.ACE;
    }

    /** Text used in save files, for example "10H". */
    public String getCode() {
        return rank.getLabel() + suit.getCode();
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Card)) {
            return false;
        }
        Card card = (Card) other;
        return rank == card.rank && suit == card.suit;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rank, suit);
    }

    @Override
    public String toString() {
        return rank.getLabel() + suit.getSymbol();
    }
}
