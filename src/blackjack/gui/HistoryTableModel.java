package blackjack.gui;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import blackjack.logic.GameSession;
import blackjack.model.RoundRecord;

/** Rows of the round history. */
class HistoryTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {"Round", "Player", "Finished", "Bet", "Result", "Net"};
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final List<RoundRecord> rounds = new ArrayList<>();
    private GameSession session;

    void show(GameSession newSession) {
        session = newSession;
        rounds.clear();
        rounds.addAll(newSession.getRounds());
        fireTableDataChanged();
    }

    /** @param row a model row; convert view rows first */
    RoundRecord getRoundAt(int row) {
        return rounds.get(row);
    }

    @Override
    public int getRowCount() {
        return rounds.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    /** Numbers are sorted by value and not as text. */
    @Override
    public Class<?> getColumnClass(int column) {
        return column == 3 || column == 5 ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int row, int column) {
        RoundRecord round = rounds.get(row);
        switch (column) {
            case 0:
                return round.getId();
            case 1:
                return session.findPlayer(round.getPlayerId()).getName();
            case 2:
                return TIME.format(round.getFinishedAt());
            case 3:
                return round.getTotalBet();
            case 4:
                return round.getResultText();
            default:
                return round.getNet();
        }
    }
}
