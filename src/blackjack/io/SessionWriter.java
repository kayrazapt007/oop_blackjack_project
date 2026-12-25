package blackjack.io;

import java.util.ArrayList;
import java.util.List;

import blackjack.logic.BlackjackGame;
import blackjack.logic.GameSession;
import blackjack.model.Card;
import blackjack.model.HandSummary;
import blackjack.model.PlayerHand;
import blackjack.model.PlayerProfile;
import blackjack.model.RoundRecord;

/** Turns a session into the lines of a save file. The format is described in docs/FILE_FORMAT.md. */
public class SessionWriter {
    static final String HEADER = "BLACKJACK-SAVE|1";

    public List<String> write(GameSession session) {
        BlackjackGame game = session.getGame();
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        lines.add(FieldCodec.join("DEALER", game.getDealerPolicy().getId()));
        lines.add(FieldCodec.join("NEXT", session.getNextPlayerNumber(), session.getNextRoundNumber()));
        for (PlayerProfile player : session.getPlayers()) {
            lines.add(FieldCodec.join("PLAYER", player.getId(), player.getName(), player.getBalance()));
        }
        if (session.getCurrentPlayer() != null) {
            lines.add(FieldCodec.join("CURRENT", session.getCurrentPlayer().getId()));
        }
        for (RoundRecord round : session.getRounds()) {
            lines.add(FieldCodec.join("ROUND", round.getId(), round.getPlayerId(), round.getFinishedAt(),
                    joinResults(round.getHands())));
        }
        lines.add(FieldCodec.join("DECK", joinCards(game.getDeckCards())));
        if (session.isRoundRunning()) {
            lines.add(FieldCodec.join("TABLE", game.getActiveIndex(), joinCards(game.getDealerHand().getCards())));
            for (PlayerHand hand : game.getPlayerHands()) {
                lines.add(FieldCodec.join("HAND", hand.getBet(), hand.isStood(), hand.isDoubled(),
                        hand.isFromSplit(), joinCards(hand.getCards())));
            }
        }
        lines.add(FieldCodec.join("END", lines.size()));
        return lines;
    }

    private String joinCards(List<Card> cards) {
        List<String> codes = new ArrayList<>();
        for (Card card : cards) {
            codes.add(card.getCode());
        }
        return String.join(" ", codes);
    }

    /** For example "100:WIN 200:LOSE" for a split round. */
    private String joinResults(List<HandSummary> hands) {
        List<String> results = new ArrayList<>();
        for (HandSummary hand : hands) {
            results.add(hand.getBet() + ":" + hand.getResult());
        }
        return String.join(" ", results);
    }
}
