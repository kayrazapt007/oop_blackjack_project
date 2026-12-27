package blackjack.logic;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import blackjack.model.DealerPolicy;
import blackjack.model.Deck;
import blackjack.model.GameRuleException;
import blackjack.model.PlayerProfile;
import blackjack.model.RoundRecord;

/**
 * Everything that belongs to one save file: players, round history, the dealer policy
 * and the game on the table. The GUI changes data only through this class.
 */
public class GameSession {
    public static final int START_BALANCE = 1000;

    /** The players by id, in the order in which they were added. */
    private final Map<String, PlayerProfile> players = new LinkedHashMap<>();
    private final List<RoundRecord> rounds = new ArrayList<>();
    private BlackjackGame game;
    private String currentPlayerId;
    private int nextPlayerNumber = 1;
    private int nextRoundNumber = 1;
    private boolean modified;

    /** A new, empty session with the standard dealer policy. */
    public GameSession() {
        this(new BlackjackGame(RuleCatalog.getDealerPolicies().get(0), new Deck(new Random())));
    }

    public GameSession(BlackjackGame game) {
        this.game = game;
    }

    /** Builds a session from loaded data. Throws if the records do not fit together. */
    public GameSession(BlackjackGame game, List<PlayerProfile> loadedPlayers, List<RoundRecord> loadedRounds,
                       String currentPlayerId, int nextPlayerNumber, int nextRoundNumber) {
        this(game);
        for (PlayerProfile player : loadedPlayers) {
            checkNameIsFree(player.getName());
            checkId(player.getId(), 'P', nextPlayerNumber);
            if (players.put(player.getId(), player) != null) {
                throw new IllegalArgumentException("Duplicate player id " + player.getId() + ".");
            }
        }
        Set<String> roundIds = new HashSet<>();
        for (RoundRecord round : loadedRounds) {
            checkId(round.getId(), 'R', nextRoundNumber);
            if (!roundIds.add(round.getId())) {
                throw new IllegalArgumentException("Duplicate round id " + round.getId() + ".");
            }
            if (!players.containsKey(round.getPlayerId())) {
                throw new IllegalArgumentException("Round " + round.getId() + " refers to an unknown player.");
            }
        }
        if (currentPlayerId != null && !players.containsKey(currentPlayerId)) {
            throw new IllegalArgumentException("The current player does not exist.");
        }
        rounds.addAll(loadedRounds);
        this.currentPlayerId = currentPlayerId;
        this.nextPlayerNumber = nextPlayerNumber;
        this.nextRoundNumber = nextRoundNumber;
    }

    /** An id is a letter and a number that has already been given, for example P001. */
    private static void checkId(String id, char letter, int nextNumber) {
        if (!id.matches(letter + "\\d{3,8}") || Integer.parseInt(id.substring(1)) >= nextNumber) {
            throw new IllegalArgumentException("Invalid id " + id + ".");
        }
    }

    // ----- players -----

    public void addPlayer(String name) {
        PlayerProfile player = new PlayerProfile(String.format("P%03d", nextPlayerNumber), name, START_BALANCE);
        checkNameIsFree(player.getName());
        nextPlayerNumber++;
        players.put(player.getId(), player);
        if (currentPlayerId == null) {
            currentPlayerId = player.getId();
        }
        modified = true;
    }

    private void checkNameIsFree(String name) {
        for (PlayerProfile player : players.values()) {
            if (player.getName().equalsIgnoreCase(name)) {
                throw new GameRuleException("A player named \"" + player.getName() + "\" already exists.");
            }
        }
    }

    public void selectPlayer(String playerId) {
        PlayerProfile player = findPlayer(playerId);
        if (isRoundRunning()) {
            throw new GameRuleException("Finish the current round before changing the player.");
        }
        currentPlayerId = player.getId();
        modified = true;
    }

    /** Players with recorded rounds are protected, because the rounds refer to them. */
    public void deletePlayer(String playerId) {
        PlayerProfile player = findPlayer(playerId);
        if (isRoundRunning()) {
            throw new GameRuleException("Finish the current round before deleting a player.");
        }
        for (RoundRecord round : rounds) {
            if (round.getPlayerId().equals(playerId)) {
                throw new GameRuleException(player.getName()
                        + " has recorded rounds. Clear the history of this player first.");
            }
        }
        players.remove(playerId);
        if (playerId.equals(currentPlayerId)) {
            currentPlayerId = players.isEmpty() ? null : players.keySet().iterator().next();
        }
        modified = true;
    }

    public PlayerProfile findPlayer(String playerId) {
        PlayerProfile player = players.get(playerId);
        if (player == null) {
            throw new GameRuleException("The player does not exist.");
        }
        return player;
    }

    // ----- playing -----

    public void deal(int bet) {
        if (currentPlayerId == null) {
            throw new GameRuleException("Add a player on the Players tab first.");
        }
        game.startRound(getCurrentPlayer(), bet);
        afterAction();
    }

    public void hit() {
        game.hit();
        afterAction();
    }

    public void stand() {
        game.stand();
        afterAction();
    }

    public void doubleDown() {
        game.doubleDown();
        afterAction();
    }

    public void split() {
        game.split();
        afterAction();
    }

    private void afterAction() {
        modified = true;
        if (game.getPhase() == GamePhase.ROUND_OVER) {
            rounds.add(new RoundRecord(String.format("R%04d", nextRoundNumber), game.getPlayer().getId(),
                    LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), game.getSummaries()));
            nextRoundNumber++;
        }
    }

    public boolean isRoundRunning() {
        return game.getPhase() == GamePhase.PLAYER_TURN;
    }

    /** A new policy starts a new game with a new deck, so it cannot be changed during a round. */
    public void changeDealerPolicy(DealerPolicy policy) {
        if (isRoundRunning()) {
            throw new GameRuleException("Finish the current round before changing the rules.");
        }
        game = new BlackjackGame(policy, new Deck(new Random()));
        modified = true;
    }

    // ----- history -----

    public void deleteRound(String roundId) {
        Iterator<RoundRecord> iterator = rounds.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getId().equals(roundId)) {
                iterator.remove();
                modified = true;
                return;
            }
        }
        throw new GameRuleException("The round does not exist.");
    }

    public void clearHistory(String playerId) {
        PlayerProfile player = findPlayer(playerId);
        int roundsBefore = rounds.size();
        Iterator<RoundRecord> iterator = rounds.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getPlayerId().equals(playerId)) {
                iterator.remove();
                modified = true;
            }
        }
        if (rounds.size() == roundsBefore) {
            throw new GameRuleException(player.getName() + " has no recorded rounds.");
        }
    }

    // ----- queries -----

    public BlackjackGame getGame() {
        return game;
    }

    /** Null if there are no players. */
    public PlayerProfile getCurrentPlayer() {
        return players.get(currentPlayerId);
    }

    public List<PlayerProfile> getPlayers() {
        return new ArrayList<>(players.values());
    }

    public List<RoundRecord> getRounds() {
        return Collections.unmodifiableList(rounds);
    }

    public int getNextPlayerNumber() {
        return nextPlayerNumber;
    }

    public int getNextRoundNumber() {
        return nextRoundNumber;
    }

    /** True if there are changes that have not been saved. */
    public boolean isModified() {
        return modified;
    }

    public void markSaved() {
        modified = false;
    }
}
