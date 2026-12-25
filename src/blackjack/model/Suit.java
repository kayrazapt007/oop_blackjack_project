package blackjack.model;

/** The four suits. The one-letter code is used in save files, the symbol on screen. */
public enum Suit {
    CLUBS('C', '\u2663', false),
    DIAMONDS('D', '\u2666', true),
    HEARTS('H', '\u2665', true),
    SPADES('S', '\u2660', false);

    private final char code;
    private final char symbol;
    private final boolean red;

    Suit(char code, char symbol, boolean red) {
        this.code = code;
        this.symbol = symbol;
        this.red = red;
    }

    public char getCode() {
        return code;
    }

    public char getSymbol() {
        return symbol;
    }

    public boolean isRed() {
        return red;
    }

    static Suit fromCode(char code) {
        for (Suit suit : values()) {
            if (suit.code == code) {
                return suit;
            }
        }
        throw new IllegalArgumentException("Unknown suit code: " + code);
    }
}
