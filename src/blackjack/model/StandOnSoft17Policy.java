package blackjack.model;

/** The dealer draws up to 16 and stands on every 17, also on a soft one. */
public class StandOnSoft17Policy implements DealerPolicy {
    @Override
    public String getId() {
        return "S17";
    }

    @Override
    public String getDescription() {
        return "Dealer stands on soft 17";
    }

    @Override
    public boolean shouldHit(HandValue value) {
        return value.getTotal() < 17;
    }
}
