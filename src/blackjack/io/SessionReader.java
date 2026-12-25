package blackjack.io;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import blackjack.logic.BlackjackGame;
import blackjack.logic.GameSession;
import blackjack.logic.RuleCatalog;
import blackjack.model.Card;
import blackjack.model.DealerPolicy;
import blackjack.model.Deck;
import blackjack.model.FlexibleAceRule;
import blackjack.model.GameRuleException;
import blackjack.model.HandResult;
import blackjack.model.HandSummary;
import blackjack.model.PlayerHand;
import blackjack.model.PlayerProfile;
import blackjack.model.RoundRecord;

/**
 * Reads the lines of a save file into a new session. The caller only receives the
 * session if every line and every relation between the records is valid, so the
 * session that is open in the application is never touched by a bad file.
 * Use a new reader for every file.
 */
public class SessionReader {
    private DealerPolicy dealerPolicy;
    private int nextPlayerNumber;
    private int nextRoundNumber;
    private String currentPlayerId;
    private final List<PlayerProfile> players = new ArrayList<>();
    private final List<RoundRecord> rounds = new ArrayList<>();
    private Deck deck;
    private int activeIndex;
    private List<Card> dealerCards;
    private final List<PlayerHand> hands = new ArrayList<>();

    public GameSession read(List<String> lines) throws SaveFormatException {
        checkFrame(lines);
        for (int i = 1; i < lines.size() - 1; i++) {
            try {
                readLine(FieldCodec.split(lines.get(i)));
            } catch (SaveFormatException | GameRuleException | IllegalArgumentException
                     | IllegalStateException | DateTimeException e) {
                throw new SaveFormatException("Line " + (i + 1) + ": " + e.getMessage());
            }
        }
        try {
            return buildSession();
        } catch (GameRuleException | IllegalArgumentException | IllegalStateException e) {
            throw new SaveFormatException(e.getMessage());
        }
    }

    /** Checks the header and the END line, which shows that the file is complete. */
    private void checkFrame(List<String> lines) throws SaveFormatException {
        if (lines.isEmpty() || !lines.get(0).equals(SessionWriter.HEADER)) {
            throw new SaveFormatException("This is not a supported Blackjack save file.");
        }
        int last = lines.size() - 1;
        if (!lines.get(last).equals(FieldCodec.join("END", last))) {
            throw new SaveFormatException("The file is incomplete: the END line is missing or wrong.");
        }
    }

    private void readLine(List<String> fields) throws SaveFormatException {
        switch (fields.get(0)) {
            case "DEALER":
                requireFields(fields, 2);
                dealerPolicy = RuleCatalog.findDealerPolicy(fields.get(1));
                break;
            case "NEXT":
                requireFields(fields, 3);
                nextPlayerNumber = readNumber(fields.get(1));
                nextRoundNumber = readNumber(fields.get(2));
                break;
            case "PLAYER":
                requireFields(fields, 4);
                players.add(new PlayerProfile(fields.get(1), fields.get(2), readNumber(fields.get(3))));
                break;
            case "CURRENT":
                requireFields(fields, 2);
                currentPlayerId = fields.get(1);
                break;
            case "ROUND":
                requireFields(fields, 5);
                rounds.add(new RoundRecord(fields.get(1), fields.get(2),
                        LocalDateTime.parse(fields.get(3)), readResults(fields.get(4))));
                break;
            case "DECK":
                requireFields(fields, 2);
                deck = new Deck(new Random(), readCards(fields.get(1)));
                break;
            case "TABLE":
                requireFields(fields, 3);
                activeIndex = readNumber(fields.get(1));
                dealerCards = readCards(fields.get(2));
                break;
            case "HAND":
                requireFields(fields, 6);
                hands.add(PlayerHand.restore(new FlexibleAceRule(), readNumber(fields.get(1)),
                        readCards(fields.get(5)), readFlag(fields.get(2)), readFlag(fields.get(3)),
                        readFlag(fields.get(4))));
                break;
            default:
                throw new SaveFormatException("Unknown line type \"" + fields.get(0) + "\".");
        }
    }

    private GameSession buildSession() throws SaveFormatException {
        if (dealerPolicy == null || deck == null) {
            throw new SaveFormatException("The DEALER or DECK line is missing.");
        }
        if (dealerCards == null && !hands.isEmpty()) {
            throw new SaveFormatException("There is a HAND line without a TABLE line.");
        }
        BlackjackGame game;
        if (dealerCards == null) {
            game = new BlackjackGame(dealerPolicy, deck);
        } else {
            game = new BlackjackGame(dealerPolicy, deck, findCurrentPlayer(), dealerCards, hands, activeIndex);
        }
        return new GameSession(game, players, rounds, currentPlayerId, nextPlayerNumber, nextRoundNumber);
    }

    private PlayerProfile findCurrentPlayer() throws SaveFormatException {
        for (PlayerProfile player : players) {
            if (player.getId().equals(currentPlayerId)) {
                return player;
            }
        }
        throw new SaveFormatException("The unfinished round has no player.");
    }

    // ----- helpers for single fields -----

    private void requireFields(List<String> fields, int count) throws SaveFormatException {
        if (fields.size() != count) {
            throw new SaveFormatException(fields.get(0) + " needs " + (count - 1) + " values.");
        }
    }

    private int readNumber(String text) throws SaveFormatException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new SaveFormatException("\"" + text + "\" is not a whole number.");
        }
    }

    private boolean readFlag(String text) throws SaveFormatException {
        if (!text.equals("true") && !text.equals("false")) {
            throw new SaveFormatException("\"" + text + "\" is not true or false.");
        }
        return text.equals("true");
    }

    private List<Card> readCards(String text) {
        List<Card> cards = new ArrayList<>();
        if (!text.isEmpty()) {
            for (String code : text.split(" ")) {
                cards.add(Card.fromCode(code));
            }
        }
        return cards;
    }

    private List<HandSummary> readResults(String text) throws SaveFormatException {
        List<HandSummary> results = new ArrayList<>();
        for (String result : text.split(" ")) {
            String[] parts = result.split(":");
            if (parts.length != 2) {
                throw new SaveFormatException("Invalid result \"" + result + "\".");
            }
            results.add(new HandSummary(readNumber(parts[0]), HandResult.valueOf(parts[1])));
        }
        return results;
    }
}
