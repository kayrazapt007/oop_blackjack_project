package blackjack.logic;

/** The steps of a round. The dealer's turn runs automatically after PLAYER_TURN. */
public enum GamePhase {
    BETTING, PLAYER_TURN, ROUND_OVER
}
