package blackjack.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import blackjack.logic.RuleCatalog;
import blackjack.model.DealerPolicy;
import blackjack.model.GameRuleException;

/** Lets the user choose the dealer policy. The choices come from the RuleCatalog. */
class SettingsPanel extends SessionPanel {
    private final JComboBox<String> policyBox = new JComboBox<>();

    SettingsPanel(MainFrame frame) {
        super(frame, new BorderLayout());
        policyBox.setName("dealerPolicy");
        for (DealerPolicy policy : RuleCatalog.getDealerPolicies()) {
            policyBox.addItem(policy.getDescription());
        }
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(Theme.padding(16));
        form.add(Theme.heading("Table rules"), Theme.cell(0, 0, 2));
        form.add(new JLabel("Dealer policy:"), Theme.cell(0, 1, 1));
        form.add(policyBox, Theme.cell(1, 1, 1));
        form.add(Theme.button("Apply", "applySettings", new ApplyHandler()), Theme.cell(1, 2, 1));
        add(form, BorderLayout.NORTH);
    }

    private class ApplyHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent event) {
            try {
                DealerPolicy policy = RuleCatalog.getDealerPolicies().get(policyBox.getSelectedIndex());
                getSession().changeDealerPolicy(policy);
                getFrame().showSuccess("New rule: " + policy.getDescription());
            } catch (GameRuleException e) {
                getFrame().showError(e.getMessage());
            }
        }
    }

    @Override
    void refresh() {
        policyBox.setSelectedItem(getSession().getGame().getDealerPolicy().getDescription());
    }
}
