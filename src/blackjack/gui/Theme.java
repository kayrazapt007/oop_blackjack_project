package blackjack.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.border.Border;

/** Colors, fonts and small helpers shared by all screens. */
final class Theme {
    static final Color HEADER = new Color(26, 51, 64);
    static final Color TABLE = new Color(36, 105, 92);
    static final Color TABLE_TEXT = new Color(230, 242, 236);
    static final Color HIGHLIGHT = new Color(242, 199, 92);
    static final Color BACKGROUND = new Color(236, 240, 236);
    static final Color TEXT = new Color(26, 43, 51);
    static final Color CARD_RED = new Color(181, 56, 58);

    private Theme() {
    }

    static Font font(int style, int size) {
        return new Font(Font.SANS_SERIF, style, size);
    }

    static Border padding(int size) {
        return BorderFactory.createEmptyBorder(size, size, size, size);
    }

    static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.BOLD, 15));
        label.setForeground(TABLE);
        return label;
    }

    /** The name identifies the button in the GUI tests. */
    static JButton button(String text, String name, ActionListener listener) {
        JButton button = new JButton(text);
        button.setName(name);
        button.addActionListener(listener);
        return button;
    }

    /** Constraints for one cell of a form that fills its column. */
    static GridBagConstraints cell(int column, int row, int width) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.gridwidth = width;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(4, 4, 4, 4);
        return constraints;
    }
}
