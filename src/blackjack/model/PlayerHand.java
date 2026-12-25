package blackjack.model;

import java.util.List;

/** A hand played by the user. It carries its own bet and ends when the player stands. */
public class PlayerHand extends Hand {
    private int bet;
    private boolean stood;
    private boolean doubled;
    private boolean fromSplit;

    public PlayerHand(HandValueRule valueRule, int bet) {
        super(valueRule);
        if (bet <= 0) {
            throw new IllegalArgumentException("The bet must be positive.");
        }
        this.bet = bet;
    }

    /**
     * Rebuilds a hand from a save file. Cards go through addCard, so an impossible
     * hand (for example one that was hit after 21) is rejected.
     */
    public static PlayerHand restore(HandValueRule valueRule, int bet, List<Card> cards,
                                     boolean stood, boolean doubled, boolean fromSplit) {
        if (cards.size() < 2) {
            throw new IllegalArgumentException("A player hand needs at least two cards.");
        }
        if (doubled && (cards.size() != 3 || !stood)) {
            throw new IllegalArgumentException("A doubled hand must have three cards and be finished.");
        }
        PlayerHand hand = new PlayerHand(valueRule, bet);
        hand.fromSplit = fromSplit;
        for (Card card : cards) {
            hand.addCard(card);
        }
        hand.stood = stood;
        hand.doubled = doubled;
        return hand;
    }

    @Override
    public String getTitle() {
        return "You";
    }

    @Override
    public boolean canTakeCard() {
        return !stood && getTotal() < TARGET && !(isSplitAce() && size() >= 2);
    }

    @Override
    public boolean isCardVisible(int index) {
        return true;
    }

    /** An ace and a ten after a split count as a normal 21, not as blackjack. */
    @Override
    public boolean isBlackjack() {
        return !fromSplit && super.isBlackjack();
    }

    public void stand() {
        requireOpen();
        stood = true;
    }

    /** Doubles the bet, takes exactly one card and ends the hand. */
    public void doubleDown(Card card) {
        requireOpen();
        if (size() != 2) {
            throw new IllegalStateException("Double is only possible with two cards.");
        }
        addCard(card);
        bet *= 2;
        doubled = true;
        stood = true;
    }

    public boolean isPair() {
        return size() == 2 && getCards().get(0).getRank() == getCards().get(1).getRank();
    }

    /** Moves the second card of a pair to a new hand with the same bet. */
    public PlayerHand split(HandValueRule valueRule) {
        requireOpen();
        if (!isPair()) {
            throw new IllegalStateException("Only two cards of the same rank can be split.");
        }
        PlayerHand second = new PlayerHand(valueRule, bet);
        second.fromSplit = true;
        fromSplit = true;
        second.addCard(removeLastCard());
        return second;
    }

    private void requireOpen() {
        if (!canTakeCard()) {
            throw new IllegalStateException("This hand is already finished.");
        }
    }

    /** Split aces receive only one more card each. */
    private boolean isSplitAce() {
        return fromSplit && size() > 0 && getCards().get(0).isAce();
    }

    public int getBet() {
        return bet;
    }

    public boolean isStood() {
        return stood;
    }

    public boolean isDoubled() {
        return doubled;
    }

    public boolean isFromSplit() {
        return fromSplit;
    }
}
