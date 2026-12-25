package blackjack.model;

/** How one player hand ended and what it pays. */
public enum HandResult {
    BLACKJACK("Blackjack"), WIN("Win"), PUSH("Push"), LOSE("Lose"), BUST("Bust");

    private final String label;

    HandResult(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Points won or lost. A blackjack pays 3:2, a normal win 1:1. */
    public int getProfit(int bet) {
        switch (this) {
            case BLACKJACK:
                return bet * 3 / 2;
            case WIN:
                return bet;
            case PUSH:
                return 0;
            default:
                return -bet;
        }
    }
}
