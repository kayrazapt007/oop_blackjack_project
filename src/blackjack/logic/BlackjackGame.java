package blackjack.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import blackjack.model.Card;
import blackjack.model.DealerHand;
import blackjack.model.DealerPolicy;
import blackjack.model.Deck;
import blackjack.model.FlexibleAceRule;
import blackjack.model.GameRuleException;
import blackjack.model.Hand;
import blackjack.model.HandSummary;
import blackjack.model.HandValueRule;
import blackjack.model.PlayerHand;
import blackjack.model.PlayerProfile;

/**
 * Plays rounds of blackjack. Every action first checks the rules and throws a
 * GameRuleException before anything is changed, so a rejected action has no effect.
 */
public class BlackjackGame {
    public static final int MIN_BET = 10;
    public static final int MAX_BET = 500;
    public static final int BET_STEP = 10;
    /** A pair can be split once. */
    public static final int MAX_HANDS = 2;

    private final DealerPolicy dealerPolicy;
    private final Deck deck;
    private final HandValueRule valueRule = new FlexibleAceRule();
    private final RoundJudge judge = new RoundJudge();

    private GamePhase phase = GamePhase.BETTING;
    private PlayerProfile player;
    private DealerHand dealerHand;
    private final List<PlayerHand> playerHands = new ArrayList<>();
    private int activeIndex;
    private final List<HandSummary> summaries = new ArrayList<>();

    public BlackjackGame(DealerPolicy dealerPolicy, Deck deck) {
        this.dealerPolicy = dealerPolicy;
        this.deck = deck;
        checkCardsAreUnique();
    }

    /** Continues an unfinished round from a save file. Throws if the data is not a legal position. */
    public BlackjackGame(DealerPolicy dealerPolicy, Deck deck, PlayerProfile player,
                         List<Card> dealerCards, List<PlayerHand> hands, int activeIndex) {
        this(dealerPolicy, deck);
        this.player = player;
        this.activeIndex = activeIndex;
        playerHands.addAll(hands);
        dealerHand = new DealerHand(valueRule, dealerPolicy);
        for (Card card : dealerCards) {
            dealerHand.addCard(card);
        }
        phase = GamePhase.PLAYER_TURN;
        checkLoadedRound();
    }

    // ----- actions -----

    public void startRound(PlayerProfile newPlayer, int bet) {
        if (phase == GamePhase.PLAYER_TURN) {
            throw new GameRuleException("Finish the current round first.");
        }
        checkBet(bet);
        newPlayer.withdraw(bet);

        if (deck.cardsLeft() < Deck.MIN_CARDS_FOR_ROUND) {
            deck.shuffle();
        }
        player = newPlayer;
        summaries.clear();
        activeIndex = 0;
        PlayerHand firstHand = new PlayerHand(valueRule, bet);
        playerHands.clear();
        playerHands.add(firstHand);
        dealerHand = new DealerHand(valueRule, dealerPolicy);

        List<Hand> dealingOrder = List.of(firstHand, dealerHand, firstHand, dealerHand);
        for (Hand hand : dealingOrder) {
            hand.addCard(deck.dealCard());
        }
        phase = GamePhase.PLAYER_TURN;
        if (firstHand.isBlackjack() || dealerHand.isBlackjack()) {
            finishRound();
        }
    }

    private static void checkBet(int bet) {
        if (bet < MIN_BET || bet > MAX_BET) {
            throw new GameRuleException("The bet must be between " + MIN_BET + " and " + MAX_BET + " points.");
        }
        if (bet % BET_STEP != 0) {
            throw new GameRuleException("The bet must be a multiple of " + BET_STEP + ".");
        }
    }

    public void hit() {
        requirePlayerTurn();
        getActiveHand().addCard(deck.dealCard());
        moveToNextOpenHand();
    }

    public void stand() {
        requirePlayerTurn();
        getActiveHand().stand();
        moveToNextOpenHand();
    }

    public void doubleDown() {
        requirePlayerTurn();
        if (!canDouble()) {
            throw new GameRuleException("Double is only possible with the first two cards.");
        }
        PlayerHand hand = getActiveHand();
        player.withdraw(hand.getBet());
        hand.doubleDown(deck.dealCard());
        moveToNextOpenHand();
    }

    public void split() {
        requirePlayerTurn();
        if (!canSplit()) {
            throw new GameRuleException("Split needs two cards of the same rank and is possible only once.");
        }
        PlayerHand first = getActiveHand();
        player.withdraw(first.getBet());
        PlayerHand second = first.split(valueRule);
        playerHands.add(second);
        first.addCard(deck.dealCard());
        second.addCard(deck.dealCard());
        moveToNextOpenHand();
    }

    public boolean canDouble() {
        return phase == GamePhase.PLAYER_TURN && getActiveHand().size() == 2;
    }

    public boolean canSplit() {
        return phase == GamePhase.PLAYER_TURN && getActiveHand().isPair() && playerHands.size() < MAX_HANDS;
    }

    private void requirePlayerTurn() {
        if (phase != GamePhase.PLAYER_TURN) {
            throw new GameRuleException("There is no hand to play. Deal first.");
        }
    }

    // ----- flow of the round -----

    private void moveToNextOpenHand() {
        while (activeIndex < playerHands.size() && !getActiveHand().canTakeCard()) {
            activeIndex++;
        }
        if (activeIndex == playerHands.size()) {
            finishRound();
        }
    }

    private void finishRound() {
        dealerHand.reveal();
        while (dealerMustPlay() && dealerHand.canTakeCard()) {
            dealerHand.addCard(deck.dealCard());
        }
        for (PlayerHand hand : playerHands) {
            HandSummary summary = new HandSummary(hand.getBet(), judge.judge(hand, dealerHand));
            player.deposit(summary.getBet() + summary.getNet());
            summaries.add(summary);
        }
        phase = GamePhase.ROUND_OVER;
    }

    /** The dealer does not draw if every player hand is already decided. */
    private boolean dealerMustPlay() {
        for (PlayerHand hand : playerHands) {
            if (!hand.isBust() && !hand.isBlackjack()) {
                return true;
            }
        }
        return false;
    }

    // ----- checks for loaded games -----

    private void checkLoadedRound() {
        if (dealerHand.size() != 2 || dealerHand.isBlackjack()) {
            throw new IllegalArgumentException("The dealer's cards are invalid.");
        }
        if (activeIndex < 0 || activeIndex >= playerHands.size() || playerHands.size() > MAX_HANDS
                || !getActiveHand().canTakeCard()) {
            throw new IllegalArgumentException("The active hand is invalid.");
        }
        for (int i = 0; i < playerHands.size(); i++) {
            PlayerHand hand = playerHands.get(i);
            checkBet(hand.isDoubled() ? hand.getBet() / 2 : hand.getBet());
            if (hand.isFromSplit() != (playerHands.size() > 1)) {
                throw new IllegalArgumentException("The split information is inconsistent.");
            }
            if (i < activeIndex && hand.canTakeCard()) {
                throw new IllegalArgumentException("An earlier hand is not finished.");
            }
        }
        checkCardsAreUnique();
    }

    /** Every card exists only once: in the deck, in the dealer's hand or in a player's hand. */
    private void checkCardsAreUnique() {
        List<Card> all = new ArrayList<>(deck.getDealingOrder());
        if (dealerHand != null) {
            all.addAll(dealerHand.getCards());
        }
        for (PlayerHand hand : playerHands) {
            all.addAll(hand.getCards());
        }
        if (new HashSet<>(all).size() < all.size()) {
            throw new IllegalArgumentException("A card exists more than once.");
        }
        if (dealerHand != null && all.size() < Deck.MIN_CARDS_FOR_ROUND) {
            throw new IllegalArgumentException("The deck has too few cards.");
        }
    }

    // ----- state for the GUI and the save file -----

    public DealerPolicy getDealerPolicy() {
        return dealerPolicy;
    }

    public GamePhase getPhase() {
        return phase;
    }

    /** The player of the current or last round; null before the first round. */
    public PlayerProfile getPlayer() {
        return player;
    }

    /** Null before the first round. */
    public DealerHand getDealerHand() {
        return dealerHand;
    }

    public List<PlayerHand> getPlayerHands() {
        return Collections.unmodifiableList(playerHands);
    }

    public int getActiveIndex() {
        return activeIndex;
    }

    public PlayerHand getActiveHand() {
        return playerHands.get(activeIndex);
    }

    /** The results of the last round, one entry per hand; empty while a round is running. */
    public List<HandSummary> getSummaries() {
        return Collections.unmodifiableList(summaries);
    }

    public List<Card> getDeckCards() {
        return deck.getDealingOrder();
    }
}
