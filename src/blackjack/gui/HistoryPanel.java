package blackjack.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

import blackjack.model.RoundRecord;

/** Sortable list of all finished rounds. */
class HistoryPanel extends SessionPanel {
    private final HistoryTableModel model = new HistoryTableModel();
    private final JTable table = new JTable(model);

    HistoryPanel(MainFrame frame) {
        super(frame, new BorderLayout(10, 10));
        table.setName("historyTable");
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(24);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(Theme.button("Delete selected round", "deleteRound", new DeleteHandler()));
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private class DeleteHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent event) {
            int viewRow = table.getSelectedRow();
            if (viewRow < 0) {
                getFrame().showError("Please select a round in the table first.");
                return;
            }
            // The table may be sorted, so the view row must be converted to the model row.
            RoundRecord round = model.getRoundAt(table.convertRowIndexToModel(viewRow));
            if (getFrame().getPrompts().confirm("Delete round " + round.getId() + " from the history?")) {
                getSession().deleteRound(round.getId());
                getFrame().showSuccess("Round " + round.getId() + " deleted.");
            } else {
                getFrame().showStatus("Nothing was deleted.");
            }
        }
    }

    @Override
    void refresh() {
        model.show(getSession());
    }
}
