package blackjack.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import blackjack.model.GameRuleException;
import blackjack.model.PlayerProfile;

/** Lists the players and offers the actions to manage them. */
class PlayersPanel extends SessionPanel {
    private final PlayerTableModel model = new PlayerTableModel();
    private final JTable table = new JTable(model);
    private final JTextField nameField = new JTextField(16);
    private final JButton addButton;
    private final JButton selectButton;
    private final JButton clearButton;
    private final JButton deleteButton;

    PlayersPanel(MainFrame frame) {
        super(frame, new BorderLayout(10, 10));
        PlayersHandler handler = new PlayersHandler();
        addButton = Theme.button("Add player", "addPlayer", handler);
        selectButton = Theme.button("Play as selected", "selectPlayer", handler);
        clearButton = Theme.button("Clear history", "clearHistory", handler);
        deleteButton = Theme.button("Delete player", "deletePlayer", handler);
        nameField.setName("playerName");
        table.setName("playerTable");
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(24);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(addButton);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(selectButton);
        buttons.add(clearButton);
        buttons.add(deleteButton);
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private class PlayersHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent event) {
            try {
                if (event.getSource() == addButton) {
                    getSession().addPlayer(nameField.getText());
                    nameField.setText("");
                    getFrame().showSuccess("Player added.");
                } else if (table.getSelectedRow() < 0) {
                    getFrame().showError("Please select a player in the table first.");
                } else {
                    changePlayer(event.getSource(), getSelectedPlayer());
                }
            } catch (GameRuleException e) {
                getFrame().showError(e.getMessage());
            }
        }
    }

    private void changePlayer(Object button, PlayerProfile player) {
        if (button == selectButton) {
            getSession().selectPlayer(player.getId());
            getFrame().showSuccess(player.getName() + " is playing now.");
        } else if (button == clearButton) {
            if (getFrame().getPrompts().confirm("Delete all recorded rounds of " + player.getName() + "?")) {
                getSession().clearHistory(player.getId());
                getFrame().showSuccess("History of " + player.getName() + " cleared.");
            } else {
                getFrame().showStatus("Nothing was deleted.");
            }
        } else if (getFrame().getPrompts().confirm("Delete the player " + player.getName() + "?")) {
            getSession().deletePlayer(player.getId());
            getFrame().showSuccess(player.getName() + " deleted.");
        } else {
            getFrame().showStatus("Nothing was deleted.");
        }
    }

    /** The table may be sorted, so the view row must be converted to the model row. */
    private PlayerProfile getSelectedPlayer() {
        return model.getPlayerAt(table.convertRowIndexToModel(table.getSelectedRow()));
    }

    @Override
    void refresh() {
        model.show(getSession());
    }
}
