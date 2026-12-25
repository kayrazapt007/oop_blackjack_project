package blackjack.test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import blackjack.logic.BlackjackGame;
import blackjack.logic.GameSession;
import blackjack.model.Card;
import blackjack.model.DealerPolicy;
import blackjack.model.Deck;
import blackjack.model.GameRuleException;
import blackjack.model.RoundRecord;
import blackjack.model.StandOnSoft17Policy;

/** Helpers for repeatable tests. */
public final class Fixtures {
    private static final List<Path> TEMPORARY_FOLDERS = new ArrayList<>();

    private Fixtures() {
    }

    /** Reads codes such as "AS 10H". */
    public static List<Card> cards(String codes) {
        List<Card> cards = new ArrayList<>();
        for (String code : codes.split(" ")) {
            cards.add(Card.fromCode(code));
        }
        return cards;
    }

    /** One player called Ada and a full deck that deals the given cards first: player, dealer, player, dealer. */
    public static GameSession session(DealerPolicy policy, String firstCards) {
        List<Card> order = cards(firstCards);
        List<Card> rest = new Deck(new Random(1)).getDealingOrder();
        rest.removeAll(order);
        order.addAll(rest);
        GameSession session = new GameSession(new BlackjackGame(policy, new Deck(new Random(1), order)));
        session.addPlayer("Ada");
        return session;
    }

    public static GameSession session(String firstCards) {
        return session(new StandOnSoft17Policy(), firstCards);
    }

    /** Returns the message of a rejected bet or "accepted". */
    static String tryDeal(GameSession session, int bet) {
        try {
            session.deal(bet);
            return "accepted";
        } catch (GameRuleException e) {
            return e.getMessage();
        }
    }

    /** Result, net points and balance of the last round. */
    static String lastRound(GameSession session) {
        RoundRecord round = session.getRounds().get(session.getRounds().size() - 1);
        return round.getResultText() + ", net " + round.getNet() + ", balance "
                + session.getCurrentPlayer().getBalance();
    }

    /** A new folder that is deleted with its content after the tests. */
    public static Path temporaryFolder() throws IOException {
        Path folder = Files.createTempDirectory("blackjack-test");
        TEMPORARY_FOLDERS.add(folder);
        return folder;
    }

    static void deleteTemporaryFolders() throws IOException {
        for (Path folder : TEMPORARY_FOLDERS) {
            delete(folder.toFile());
        }
    }

    private static void delete(File file) throws IOException {
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                delete(child);
            }
        }
        Files.delete(file.toPath());
    }
}
