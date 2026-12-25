package blackjack.logic;

/** The moves that the practice mode compares. */
public enum Move {
    HIT("Hit"), STAND("Stand"), DOUBLE("Double");

    private final String label;

    Move(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
