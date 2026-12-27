package blackjack.test;

import static blackjack.test.Fixtures.cards;
import static blackjack.test.Fixtures.lastRound;
import static blackjack.test.Fixtures.session;
import static blackjack.test.Fixtures.tryDeal;

import java.util.HashSet;
import java.util.List;
import java.util.Random;

import blackjack.logic.BlackjackGame;
import blackjack.logic.GameSession;
import blackjack.logic.PracticeHand;
import blackjack.logic.RuleCatalog;
import blackjack.model.Card;
import blackjack.model.DealerHand;
import blackjack.model.DealerPolicy;
import blackjack.model.Deck;
import blackjack.model.FlexibleAceRule;
import blackjack.model.GameRuleException;
import blackjack.model.Hand;
import blackjack.model.HandValue;
import blackjack.model.HandValueRule;
import blackjack.model.HardTotalRule;
import blackjack.model.HitSoft17Policy;
import blackjack.model.PlayerHand;
import blackjack.model.StandOnSoft17Policy;

/** Tests of the model and logic packages. */
class CoreTests {
    private final TestRunner runner;

    CoreTests(TestRunner runner) {
        this.runner = runner;
    }

    void runAll() {
        testAceValues();
        testHandValueRules();
        testHandSubclasses();
        testStandOnSoft17();
        testEncapsulatedCards();
        testDeck();
        testWin();
        testBlackjack();
        testPush();
        testBust();
        testDouble();
        testDoubleWithoutPoints();
        testSplit();
        testSplitLimits();
        testInvalidBets();
        testInvalidOrder();
        testManyRounds();
        testPlayerNames();
        testDeletePlayer();
        testPractice();
        testHitSoft17();
        testPolicyChangesRound();
        testLongestName();
        testClearEmptyHistory();
        testChangePlayerDuringRound();
    }

    // ----- hands, rules and deck -----

    private void testAceValues() {
        HandValueRule rule = new FlexibleAceRule();
        runner.check("C01", "Flexible ace values", "A 6; A 6 K; A A 9; K Q 2", "soft 17; 17; soft 21; 22",
                rule.evaluate(cards("AS 6H")) + "; " + rule.evaluate(cards("AS 6H KD")) + "; "
                        + rule.evaluate(cards("AS AH 9D")) + "; " + rule.evaluate(cards("KS QH 2D")));
    }

    private void testHandValueRules() {
        StringBuilder text = new StringBuilder();
        for (HandValueRule rule : new HandValueRule[] {new FlexibleAceRule(), new HardTotalRule()}) {
            text.append(rule.getClass().getSimpleName()).append(' ').append(rule.evaluate(cards("AS 6H"))).append("; ");
        }
        runner.check("C02", "Both HandValueRule implementations", "A 6 through the interface",
                "FlexibleAceRule soft 17; HardTotalRule 7; ", text.toString());
    }

    private void testHandSubclasses() {
        HandValueRule rule = new FlexibleAceRule();
        Hand[] hands = {new PlayerHand(rule, 10), new DealerHand(rule, new StandOnSoft17Policy())};
        StringBuilder text = new StringBuilder();
        for (Hand hand : hands) {
            hand.addCard(Card.fromCode("10S"));
            hand.addCard(Card.fromCode("7H"));
            text.append(hand.getTitle()).append(": ").append(hand.describeTotal())
                    .append(", second card visible ").append(hand.isCardVisible(1))
                    .append(", may draw ").append(hand.canTakeCard()).append("; ");
        }
        runner.check("C03", "Overridden methods of both Hand subclasses", "The same cards 10 7 in both hands",
                "You: Total: 17, second card visible true, may draw true; "
                        + "Dealer: Showing 10, second card visible false, may draw false; ", text.toString());
    }

    private void testStandOnSoft17() {
        runner.check("C04", "StandOnSoft17Policy", "Hit on 16, soft 17, hard 17?", "true false false",
                describePolicy(new StandOnSoft17Policy()));
    }

    private void testHitSoft17() {
        runner.check("C21", "HitSoft17Policy", "Hit on 16, soft 17, hard 17?", "true true false",
                describePolicy(new HitSoft17Policy()));
    }

    private void testPolicyChangesRound() {
        StringBuilder text = new StringBuilder();
        for (DealerPolicy policy : RuleCatalog.getDealerPolicies()) {
            GameSession session = session(policy, "10S AH 8S 6H 4D");
            session.deal(50);
            session.stand();
            text.append(policy.getId()).append(": ").append(lastRound(session)).append("; ");
        }
        runner.check("C22", "The dealer policy changes a round", "Same cards: 10 8 against A 6, next card 4",
                "S17: Win, net 50, balance 1050; H17: Lose, net -50, balance 950; ", text.toString());
    }

    private String describePolicy(DealerPolicy policy) {
        return policy.shouldHit(new HandValue(16, false)) + " " + policy.shouldHit(new HandValue(17, true)) + " "
                + policy.shouldHit(new HandValue(17, false));
    }

    private void testEncapsulatedCards() {
        Hand hand = new PlayerHand(new FlexibleAceRule(), 10);
        String actual;
        try {
            hand.getCards().add(Card.fromCode("AS"));
            actual = "the list was changed";
        } catch (UnsupportedOperationException e) {
            actual = "rejected, " + hand.size() + " cards";
        }
        runner.check("C05", "Encapsulated card list", "Add a card through getCards()", "rejected, 0 cards", actual);
    }

    private void testDeck() {
        Deck deck = new Deck(new Random(5));
        int different = new HashSet<>(deck.getDealingOrder()).size();
        deck.dealCard();
        int left = deck.cardsLeft();
        deck.shuffle();
        runner.check("C06", "Deck contents", "New deck, deal one card, shuffle",
                "52 different cards, 51 after dealing, 52 after shuffling",
                different + " different cards, " + left + " after dealing, " + deck.cardsLeft() + " after shuffling");
    }

    // ----- complete rounds -----

    private void testWin() {
        GameSession session = session("10S 10H 9S 8H");
        session.deal(50);
        session.stand();
        runner.check("C07", "Normal win", "Bet 50; 10 9 against 10 8, stand", "Win, net 50, balance 1050",
                lastRound(session));
    }

    private void testBlackjack() {
        GameSession session = session("AS 9H KS 5H");
        session.deal(50);
        runner.check("C08", "Blackjack pays 3:2 and ends the round", "Bet 50; A K against 9 5",
                "Blackjack, net 75, balance 1075", lastRound(session));
    }

    private void testPush() {
        GameSession session = session("10S 10H 8S 8H AS AH KS QH");
        session.deal(50);
        session.stand();
        String first = lastRound(session);
        session.deal(50);
        runner.check("C09", "Equal totals", "10 8 against 10 8, stand; then blackjack against blackjack",
                "Push, net 0, balance 1000; Push, net 0, balance 1000", first + "; " + lastRound(session));
    }

    private void testBust() {
        GameSession session = session("10S 10H 6S 6H KD");
        session.deal(50);
        session.hit();
        runner.check("C10", "Bust", "Bet 50; 10 6 hits a K", "Bust, net -50, balance 950", lastRound(session));
    }

    private void testDouble() {
        GameSession session = session("6S 10H 5S 7H 10D");
        session.deal(100);
        session.doubleDown();
        runner.check("C11", "Double", "Bet 100; 6 5 doubles and gets a 10; dealer 10 7",
                "Win, net 200, balance 1200", lastRound(session));
    }

    private void testDoubleWithoutPoints() {
        GameSession session = session("8S 10H 8D 7H 3S KD");
        session.deal(500);
        session.split();
        String actual;
        try {
            session.doubleDown();
            actual = "accepted";
        } catch (GameRuleException e) {
            actual = e.getMessage();
        }
        PlayerHand hand = session.getGame().getActiveHand();
        runner.check("C12", "Double without enough points", "1000 points; bet 500, split 8 8, then double",
                "Not enough points: 500 needed, 0 available. Bet 500, 2 cards",
                actual + " Bet " + hand.getBet() + ", " + hand.size() + " cards");
    }

    private void testSplit() {
        GameSession session = session("8S 10H 8D 9H 3S KD 10C");
        session.deal(100);
        session.split();
        session.hit();
        session.stand();
        String pair = lastRound(session);
        GameSession aces = session("AS 10H AD 7H KD 5C");
        aces.deal(100);
        aces.split();
        runner.check("C13", "Split", "8 8 against 10 9: first hand hits to 21, second stands on 18; "
                        + "A A against 10 7: gets K and 5",
                "Win / Lose, net 0, balance 1000; Win / Lose, net 0, balance 1000", pair + "; " + lastRound(aces));
    }

    private void testSplitLimits() {
        GameSession tens = session("10S 9H KD 7H");
        tens.deal(10);
        GameSession eights = session("8S 10H 8D 7H 8C 8H");
        eights.deal(10);
        eights.split();
        runner.check("C14", "Split limits", "10 K; 8 8 split into 8 8 and 8 8", "false; false",
                tens.getGame().canSplit() + "; " + eights.getGame().canSplit());
    }

    // ----- invalid actions and repeated operations -----

    private void testInvalidBets() {
        GameSession session = session("10S 10H 9S 8H");
        String range = "The bet must be between 10 and 500 points. ";
        runner.check("C15", "Invalid bets", "Bets 0, 510 and 15",
                range + range + "The bet must be a multiple of 10. Balance 1000",
                tryDeal(session, 0) + " " + tryDeal(session, 510) + " " + tryDeal(session, 15) + " Balance "
                        + session.getCurrentPlayer().getBalance());
    }

    private void testInvalidOrder() {
        GameSession session = session("10S 10H 5S 8H");
        String early;
        try {
            session.hit();
            early = "accepted";
        } catch (GameRuleException e) {
            early = e.getMessage();
        }
        session.deal(50);
        runner.check("C16", "Invalid order of actions", "Hit before Deal; Deal during a round",
                "There is no hand to play. Deal first. Finish the current round first. Balance 950",
                early + " " + tryDeal(session, 50) + " Balance " + session.getCurrentPlayer().getBalance());
    }

    private void testManyRounds() {
        String actual = "all balances are correct";
        Random random = new Random(87);
        for (DealerPolicy policy : RuleCatalog.getDealerPolicies()) {
            for (int i = 0; i < 20; i++) {
                GameSession session = new GameSession(new BlackjackGame(policy, new Deck(random)));
                session.addPlayer("Ada");
                int expected = 1000;
                while (session.getRounds().size() < 500 && session.getCurrentPlayer().getBalance() >= 10) {
                    session.deal(10);
                    while (session.isRoundRunning()) {
                        playRandomMove(session, random);
                    }
                    expected += session.getRounds().get(session.getRounds().size() - 1).getNet();
                    if (session.getCurrentPlayer().getBalance() != expected) {
                        actual = "wrong balance in round " + session.getRounds().size();
                    }
                }
            }
        }
        runner.check("C17", "Many random rounds", "20 sessions with up to 500 rounds and random moves for each policy",
                "all balances are correct", actual);
    }

    private void playRandomMove(GameSession session, Random random) {
        boolean enoughPoints = session.getCurrentPlayer().getBalance() >= 10;
        if (session.getGame().canSplit() && enoughPoints) {
            session.split();
        } else if (session.getGame().canDouble() && enoughPoints && random.nextInt(4) == 0) {
            session.doubleDown();
        } else if (random.nextBoolean()) {
            session.hit();
        } else {
            session.stand();
        }
    }

    // ----- players and practice -----

    private void testPlayerNames() {
        GameSession session = session("10S 10H 9S 8H");
        StringBuilder text = new StringBuilder();
        for (String name : new String[] {"ada", "  ", "abcdefghijklmnopqrstu"}) {
            try {
                session.addPlayer(name);
                text.append("accepted ");
            } catch (GameRuleException e) {
                text.append(e.getMessage()).append(' ');
            }
        }
        runner.check("C18", "Player names", "\"ada\", \"  \" and 21 letters while Ada exists",
                "A player named \"Ada\" already exists. Please enter a player name. "
                        + "The name can have at most 20 characters. 1 player",
                text.toString() + session.getPlayers().size() + " player");
    }

    private void testLongestName() {
        GameSession session = session("10S 10H 9S 8H");
        String actual;
        try {
            session.addPlayer("abcdefghijklmnopqrst");
            actual = "accepted";
        } catch (GameRuleException e) {
            actual = e.getMessage();
        }
        runner.check("C23", "Longest player name", "A name with exactly 20 letters", "accepted, 2 players",
                actual + ", " + session.getPlayers().size() + " players");
    }

    private void testDeletePlayer() {
        GameSession session = session("10S 10H 9S 8H");
        session.deal(50);
        session.stand();
        String first;
        try {
            session.deletePlayer("P001");
            first = "deleted";
        } catch (GameRuleException e) {
            first = e.getMessage();
        }
        session.clearHistory("P001");
        session.deletePlayer("P001");
        runner.check("C19", "Players with rounds are protected", "Delete Ada; clear the history; delete again",
                "Ada has recorded rounds. Clear the history of this player first. Then 0 players",
                first + " Then " + session.getPlayers().size() + " players");
    }

    private void testClearEmptyHistory() {
        GameSession session = session("10S 10H 9S 8H");
        String actual;
        try {
            session.clearHistory("P001");
            actual = "cleared";
        } catch (GameRuleException e) {
            actual = e.getMessage();
        }
        runner.check("C24", "Clear an empty history", "Clear the history of Ada, who has no rounds",
                "Ada has no recorded rounds.", actual);
    }

    private void testChangePlayerDuringRound() {
        GameSession session = session("10S 10H 5S 8H");
        session.addPlayer("Ece");
        session.deal(50);
        String actual;
        try {
            session.selectPlayer("P002");
            actual = "changed";
        } catch (GameRuleException e) {
            actual = e.getMessage();
        }
        runner.check("C25", "Change the player during a round", "Ada plays a round; select Ece",
                "Finish the current round before changing the player. Current player: Ada",
                actual + " Current player: " + session.getCurrentPlayer().getName());
    }

    private void testPractice() {
        String[][] questions = {{"6S 5S", "6H"}, {"6S 5S", "KH"}, {"10S 2S", "KH"}, {"10S 6S", "6H"}};
        StringBuilder text = new StringBuilder();
        for (String[] question : questions) {
            List<Card> playerCards = cards(question[0]);
            PracticeHand hand = new PracticeHand(
                    new StandOnSoft17Policy(), playerCards, Card.fromCode(question[1]), new Random(87));
            hand.calculateOdds();
            text.append(hand.getBestMove().getLabel()).append(' ');
        }
        PracticeHand sixteen = new PracticeHand(
                new StandOnSoft17Policy(), cards("10S 6S"), Card.fromCode("6H"), new Random(87));
        text.append(String.format("%.0f%%", sixteen.getBustPercent()));
        runner.check("C20", "Best moves and bust chance in the practice mode",
                "11 against 6; 11 against K; 12 against K; 16 against 6; next card on 16 (29 of 49 cards bust)",
                "Double Double Hit Stand 59%", text.toString());
    }
}
