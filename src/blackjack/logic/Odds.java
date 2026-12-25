package blackjack.logic;

import blackjack.model.HandSummary;

/** Counts the results of many simulated rounds with the same move. */
public class Odds {
    private int rounds;
    private int wins;
    private int pushes;
    private long netPoints;

    void add(HandSummary summary) {
        rounds++;
        netPoints += summary.getNet();
        if (summary.getNet() > 0) {
            wins++;
        } else if (summary.getNet() == 0) {
            pushes++;
        }
    }

    public double getWinPercent() {
        return 100.0 * wins / rounds;
    }

    public double getPushPercent() {
        return 100.0 * pushes / rounds;
    }

    public double getLosePercent() {
        return 100.0 * (rounds - wins - pushes) / rounds;
    }

    /** Average points won or lost per round. */
    public double getAverageNet() {
        return (double) netPoints / rounds;
    }
}
