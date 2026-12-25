package blackjack.gui;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import blackjack.logic.GameSession;
import blackjack.model.PlayerProfile;

/** Rows of the player list. */
class PlayerTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {"Id", "Name", "Points", "Playing"};

    private List<PlayerProfile> players = new ArrayList<>();
    private PlayerProfile currentPlayer;

    void show(GameSession session) {
        players = session.getPlayers();
        currentPlayer = session.getCurrentPlayer();
        fireTableDataChanged();
    }

    /** @param row a model row; convert view rows first */
    PlayerProfile getPlayerAt(int row) {
        return players.get(row);
    }

    @Override
    public int getRowCount() {
        return players.size();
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
        return column == 2 ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int row, int column) {
        PlayerProfile player = players.get(row);
        switch (column) {
            case 0:
                return player.getId();
            case 1:
                return player.getName();
            case 2:
                return player.getBalance();
            default:
                return player == currentPlayer ? "yes" : "";
        }
    }
}
