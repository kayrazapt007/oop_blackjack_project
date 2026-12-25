package blackjack.logic;

import blackjack.model.DealerHand;
import blackjack.model.HandResult;
import blackjack.model.PlayerHand;

/** Compares a finished player hand with the dealer's hand. */
public class RoundJudge {

    public HandResult judge(PlayerHand player, DealerHand dealer) {
        if (player.isBust()) {
            return HandResult.BUST;
        }
        if (player.isBlackjack() && !dealer.isBlackjack()) {
            return HandResult.BLACKJACK;
        }
        if (dealer.isBlackjack() && !player.isBlackjack()) {
            return HandResult.LOSE;
        }
        if (dealer.isBust() || player.getTotal() > dealer.getTotal()) {
            return HandResult.WIN;
        }
        return player.getTotal() == dealer.getTotal() ? HandResult.PUSH : HandResult.LOSE;
    }
}
