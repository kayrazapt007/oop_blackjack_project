package blackjack.model;

/** An action or input that the rules of the application do not allow. The message is shown to the user. */
public class GameRuleException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public GameRuleException(String message) {
        super(message);
    }
}
