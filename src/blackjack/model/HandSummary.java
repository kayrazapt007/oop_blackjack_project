package blackjack.model;

/** The bet and the result of one finished player hand. */
public class HandSummary {
    private final int bet;
    private final HandResult result;

    public HandSummary(int bet, HandResult result) {
        if (bet <= 0) {
            throw new IllegalArgumentException("The bet must be positive.");
        }
        this.bet = bet;
        this.result = result;
    }

    public int getBet() {
        return bet;
    }

    public HandResult getResult() {
        return result;
    }

    /** Points won (positive) or lost (negative). */
    public int getNet() {
        return result.getProfit(bet);
    }
}
