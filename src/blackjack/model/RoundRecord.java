package blackjack.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One finished round in the history. It refers to its player by the stable player id. */
public class RoundRecord {
    private final String id;
    private final String playerId;
    private final LocalDateTime finishedAt;
    private final List<HandSummary> hands;

    public RoundRecord(String id, String playerId, LocalDateTime finishedAt, List<HandSummary> hands) {
        if (hands.isEmpty()) {
            throw new IllegalArgumentException("A round needs at least one hand.");
        }
        this.id = id;
        this.playerId = playerId;
        this.finishedAt = finishedAt;
        this.hands = new ArrayList<>(hands);
    }

    public String getId() {
        return id;
    }

    public String getPlayerId() {
        return playerId;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public List<HandSummary> getHands() {
        return Collections.unmodifiableList(hands);
    }

    public int getTotalBet() {
        int total = 0;
        for (HandSummary hand : hands) {
            total += hand.getBet();
        }
        return total;
    }

    public int getNet() {
        int net = 0;
        for (HandSummary hand : hands) {
            net += hand.getNet();
        }
        return net;
    }

    /** For example "Win" or "Win / Lose" after a split. */
    public String getResultText() {
        StringBuilder text = new StringBuilder();
        for (HandSummary hand : hands) {
            if (text.length() > 0) {
                text.append(" / ");
            }
            text.append(hand.getResult().getLabel());
        }
        return text.toString();
    }
}
