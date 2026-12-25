package blackjack.model;

import java.util.Objects;

/** The dealer's hand. The second card stays hidden and a DealerPolicy decides about drawing. */
public class DealerHand extends Hand {
    private final DealerPolicy policy;
    private boolean revealed;

    public DealerHand(HandValueRule valueRule, DealerPolicy policy) {
        super(valueRule);
        this.policy = Objects.requireNonNull(policy, "policy");
    }

    @Override
    public String getTitle() {
        return "Dealer";
    }

    /** Two cards are dealt first; after the hole card is shown the policy takes over. */
    @Override
    public boolean canTakeCard() {
        if (size() < 2) {
            return true;
        }
        return revealed && policy.shouldHit(getValue());
    }

    @Override
    public boolean isCardVisible(int index) {
        return revealed || index == 0;
    }

    public void reveal() {
        revealed = true;
    }
}
