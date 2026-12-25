package blackjack.model;

/** Like the standard policy, but the dealer also draws on a soft 17. */
public class HitSoft17Policy implements DealerPolicy {
    @Override
    public String getId() {
        return "H17";
    }

    @Override
    public String getDescription() {
        return "Dealer hits soft 17";
    }

    @Override
    public boolean shouldHit(HandValue value) {
        return value.getTotal() < 17 || (value.getTotal() == 17 && value.isSoft());
    }
}
