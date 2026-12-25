package blackjack.model;

/** The total of a hand. It is soft when an ace is currently counted as 11. */
public final class HandValue {
    private static final int ACE_BONUS = 10;

    private final int total;
    private final boolean soft;

    public HandValue(int total, boolean soft) {
        this.total = total;
        this.soft = soft;
    }

    /** Counts one ace as 11 if that does not pass 21. In the hard total every ace is 1. */
    public static HandValue best(int hardTotal, boolean hasAce) {
        if (hasAce && hardTotal + ACE_BONUS <= Hand.TARGET) {
            return new HandValue(hardTotal + ACE_BONUS, true);
        }
        return new HandValue(hardTotal, false);
    }

    public int getTotal() {
        return total;
    }

    public boolean isSoft() {
        return soft;
    }

    @Override
    public String toString() {
        return (soft ? "soft " : "") + total;
    }
}
