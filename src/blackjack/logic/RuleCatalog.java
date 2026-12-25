package blackjack.logic;

import java.util.List;

import blackjack.model.DealerPolicy;
import blackjack.model.HitSoft17Policy;
import blackjack.model.StandOnSoft17Policy;

/** The dealer policies that can be selected in the settings and stored in a save file. */
public final class RuleCatalog {
    private static final List<DealerPolicy> DEALER_POLICIES =
            List.of(new StandOnSoft17Policy(), new HitSoft17Policy());

    private RuleCatalog() {
    }

    public static List<DealerPolicy> getDealerPolicies() {
        return DEALER_POLICIES;
    }

    public static DealerPolicy findDealerPolicy(String id) {
        for (DealerPolicy policy : DEALER_POLICIES) {
            if (policy.getId().equals(id)) {
                return policy;
            }
        }
        throw new IllegalArgumentException("Unknown dealer policy: " + id);
    }
}
