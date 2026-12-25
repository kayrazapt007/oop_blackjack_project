package blackjack.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutionException;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;

import blackjack.logic.Move;
import blackjack.logic.Odds;
import blackjack.logic.PracticeHand;
import blackjack.model.Hand;

/** Practice mode: choose the best move and compare it with the chances of all moves. */
class PracticePanel extends SessionPanel {
    private final TablePanel table = new TablePanel();
    private final JLabel question = new JLabel();
    private final JTextArea oddsArea = new JTextArea(6, 50);
    private final JButton hitButton;
    private final JButton standButton;
    private final JButton doubleButton;
    private final JButton nextButton;
    private PracticeHand practiceHand;

    PracticePanel(MainFrame frame) {
        super(frame, new BorderLayout(10, 10));
        AnswerHandler answerHandler = new AnswerHandler();
        hitButton = Theme.button("Hit", "practiceHit", answerHandler);
        standButton = Theme.button("Stand", "practiceStand", answerHandler);
        doubleButton = Theme.button("Double", "practiceDouble", answerHandler);
        nextButton = Theme.button("Next hand", "practiceNext", new NextHandler());
        question.setName("practiceQuestion");
        question.setFont(Theme.font(Font.BOLD, 16));
        oddsArea.setName("practiceOdds");
        oddsArea.setEditable(false);
        oddsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(hitButton);
        buttons.add(standButton);
        buttons.add(doubleButton);
        buttons.add(nextButton);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(new JScrollPane(oddsArea), BorderLayout.CENTER);
        add(question, BorderLayout.NORTH);
        add(table, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void dealQuestion() {
        showQuestion(PracticeHand.deal(getSession().getGame().getDealerPolicy(), new Random()));
    }

    /** Package-private so that a test can show a known question. */
    void showQuestion(PracticeHand newHand) {
        practiceHand = newHand;
        List<Hand> playerHands = new ArrayList<>();
        playerHands.add(practiceHand.createPlayerHand());
        table.showHands(practiceHand.createDealerHand(), playerHands, 0, new ArrayList<>());
        question.setText("What is the best move? The dealer has no blackjack.");
        oddsArea.setText("The chances appear after your answer.");
        setAnswerEnabled(true);
        nextButton.setEnabled(true);
    }

    private void setAnswerEnabled(boolean enabled) {
        hitButton.setEnabled(enabled);
        standButton.setEnabled(enabled);
        doubleButton.setEnabled(enabled);
    }

    private class AnswerHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent event) {
            Move answer = Move.DOUBLE;
            if (event.getSource() == hitButton) {
                answer = Move.HIT;
            } else if (event.getSource() == standButton) {
                answer = Move.STAND;
            }
            setAnswerEnabled(false);
            nextButton.setEnabled(false);
            question.setText("Calculating the chances\u2026");
            new OddsWorker(answer).execute();
        }
    }

    private class NextHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent event) {
            dealQuestion();
        }
    }

    /** Plays the rounds outside the event-dispatch thread, so the window stays responsive. */
    private class OddsWorker extends SwingWorker<Void, Void> {
        private final Move answer;

        OddsWorker(Move answer) {
            this.answer = answer;
        }

        @Override
        protected Void doInBackground() {
            practiceHand.calculateOdds();
            return null;
        }

        /** Runs on the event-dispatch thread again. */
        @Override
        protected void done() {
            try {
                get();
                showOdds(answer);
            } catch (InterruptedException | ExecutionException e) {
                getFrame().showError("The chances could not be calculated: " + e.getMessage());
            }
            nextButton.setEnabled(true);
        }
    }

    private void showOdds(Move answer) {
        String best = practiceHand.getBestMove().getLabel();
        question.setText(practiceHand.isGoodMove(answer) ? "Correct: " + answer.getLabel() + " is a good move."
                : "Not the best move. Better: " + best + ".");
        StringBuilder text = new StringBuilder("            Win     Push     Lose   Average for a bet of "
                + PracticeHand.BET + "\n");
        for (Move move : Move.values()) {
            Odds odds = practiceHand.getOdds(move);
            text.append(String.format("%-7s %6.1f%%  %6.1f%%  %6.1f%%   %+.0f points%n", move.getLabel(),
                    odds.getWinPercent(), odds.getPushPercent(), odds.getLosePercent(), odds.getAverageNet()));
        }
        text.append(String.format("The next card busts your hand with a chance of %.1f%%.",
                practiceHand.getBustPercent()));
        oddsArea.setText(text.toString());
    }

    @Override
    void refresh() {
        if (practiceHand == null) {
            dealQuestion();
        }
        table.setFooter("Practice without points");
    }
}
