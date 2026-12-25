package blackjack.model;

/** A player with a stable id, a name and virtual points. */
public class PlayerProfile {
    public static final int MAX_NAME_LENGTH = 20;
    private static final int MAX_BALANCE = 1_000_000_000;

    private final String id;
    private final String name;
    private int balance;

    public PlayerProfile(String id, String name, int balance) {
        this.id = id;
        this.name = checkName(name);
        if (balance < 0 || balance > MAX_BALANCE) {
            throw new IllegalArgumentException("The balance is out of range.");
        }
        this.balance = balance;
    }

    /** Returns the trimmed name or throws an exception that explains the problem. */
    private static String checkName(String name) {
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new GameRuleException("Please enter a player name.");
        }
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new GameRuleException("The name can have at most " + MAX_NAME_LENGTH + " characters.");
        }
        for (char c : trimmed.toCharArray()) {
            if (Character.isISOControl(c)) {
                throw new GameRuleException("The name contains an invalid character.");
            }
        }
        return trimmed;
    }

    public void withdraw(int points) {
        if (points <= 0) {
            throw new IllegalArgumentException("Points must be positive.");
        }
        if (points > balance) {
            throw new GameRuleException(
                    "Not enough points: " + points + " needed, " + balance + " available.");
        }
        balance -= points;
    }

    public void deposit(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Points cannot be negative.");
        }
        balance += points;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getBalance() {
        return balance;
    }
}
