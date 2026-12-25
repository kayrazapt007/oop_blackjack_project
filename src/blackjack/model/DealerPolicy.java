package blackjack.model;

/** Strategy for the dealer's fixed drawing rule. */
public interface DealerPolicy {
    /** Short stable identifier used in save files. */
    String getId();

    String getDescription();

    boolean shouldHit(HandValue value);
}
