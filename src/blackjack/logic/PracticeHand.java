package blackjack.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import blackjack.model.Card;
import blackjack.model.DealerHand;
import blackjack.model.DealerPolicy;
import blackjack.model.Deck;
import blackjack.model.FlexibleAceRule;
import blackjack.model.Hand;
import blackjack.model.HandSummary;
import blackjack.model.HandValueRule;
import blackjack.model.HardTotalRule;
import blackjack.model.PlayerHand;

/**
 * One practice question: two player cards against one dealer card. The chances of each
 * move are estimated by playing the hand many times with the cards that are not visible.
 */
public class PracticeHand {
    /** The bet of a practice hand. No real player pays it; averages are shown for this bet. */
    public static final int BET = 100;
    private static final int ROUNDS_PER_MOVE = 100_000;
    /** The estimates vary a little, so moves this close to the best one also count as correct. */
    private static final double TOLERANCE = 2;

    private final Random random;
    private final HandValueRule valueRule = new FlexibleAceRule();
    private final RoundJudge judge = new RoundJudge();
    private final DealerPolicy policy;
    private final List<Card> playerCards;
    private final Card dealerCard;
    private final List<Card> unseenCards;
    private final Map<Move, Odds> odds = new HashMap<>();

    public PracticeHand(DealerPolicy policy, List<Card> playerCards, Card dealerCard, Random random) {
        this.policy = policy;
        this.playerCards = new ArrayList<>(playerCards);
        this.dealerCard = dealerCard;
        this.random = random;
        unseenCards = new Deck(random).getDealingOrder();
        unseenCards.removeAll(playerCards);
        unseenCards.remove(dealerCard);
    }

    /** Deals a random question. Pairs and blackjacks are skipped, because Split is not compared. */
    public static PracticeHand deal(DealerPolicy policy, Random random) {
        while (true) {
            Deck deck = new Deck(random);
            List<Card> cards = List.of(deck.dealCard(), deck.dealCard());
            PracticeHand practiceHand = new PracticeHand(policy, cards, deck.dealCard(), random);
            PlayerHand hand = practiceHand.createPlayerHand();
            if (!hand.isPair() && !hand.isBlackjack()) {
                return practiceHand;
            }
        }
    }

    public PlayerHand createPlayerHand() {
        PlayerHand hand = new PlayerHand(valueRule, BET);
        for (Card card : playerCards) {
            hand.addCard(card);
        }
        return hand;
    }

    public DealerHand createDealerHand() {
        DealerHand hand = new DealerHand(valueRule, policy);
        hand.addCard(dealerCard);
        return hand;
    }

    /** The chance that the next card busts the hand, in percent. */
    public double getBustPercent() {
        int hardTotal = new HardTotalRule().evaluate(playerCards).getTotal();
        int bustCards = 0;
        for (Card card : unseenCards) {
            if (hardTotal + card.getPoints() > Hand.TARGET) {
                bustCards++;
            }
        }
        return 100.0 * bustCards / unseenCards.size();
    }

    // ----- simulation -----

    /** Plays all rounds. This takes a moment, so the GUI calls it in a background thread. */
    public void calculateOdds() {
        for (Move move : Move.values()) {
            Odds result = new Odds();
            for (int i = 0; i < ROUNDS_PER_MOVE; i++) {
                result.add(playRound(move));
            }
            odds.put(move, result);
        }
    }

    private HandSummary playRound(Move move) {
        DealerHand dealer;
        do {
            // The dealer has already checked for blackjack, so such a hole card is impossible.
            Collections.shuffle(unseenCards, random);
            dealer = createDealerHand();
            dealer.addCard(unseenCards.get(0));
        } while (dealer.isBlackjack());

        int next = 1;
        PlayerHand player = createPlayerHand();
        if (move == Move.DOUBLE) {
            player.doubleDown(unseenCards.get(next++));
        } else if (move == Move.HIT) {
            do {
                player.addCard(unseenCards.get(next++));
            } while (player.canTakeCard() && shouldHitAgain(player));
        }
        dealer.reveal();
        while (!player.isBust() && dealer.canTakeCard()) {
            dealer.addCard(unseenCards.get(next++));
        }
        return new HandSummary(player.getBet(), judge.judge(player, dealer));
    }

    /** A simple strategy for the cards after the first hit. */
    private boolean shouldHitAgain(PlayerHand player) {
        if (player.getValue().isSoft()) {
            return player.getTotal() < 18;
        }
        boolean strongDealer = dealerCard.isAce() || dealerCard.getPoints() >= 7;
        return player.getTotal() < (strongDealer ? 17 : 12);
    }

    // ----- results, available after calculateOdds() -----

    public Odds getOdds(Move move) {
        return odds.get(move);
    }

    public Move getBestMove() {
        Move best = Move.STAND;
        for (Move move : Move.values()) {
            if (odds.get(move).getAverageNet() > odds.get(best).getAverageNet()) {
                best = move;
            }
        }
        return best;
    }

    public boolean isGoodMove(Move move) {
        return odds.get(move).getAverageNet() >= odds.get(getBestMove()).getAverageNet() - TOLERANCE;
    }
}
