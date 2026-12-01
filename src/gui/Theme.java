package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.BorderUIResource;

/**
 * The look of the application in one place, white backgrounds with blue accents
 * Every screen asks this class for its colours, fonts, buttons and cards,
 * so changing a colour here changes it everywhere.
 *
 * It holds only static constants and static methods, so it is never created.
 *
 * Name: Aikaterini Balanika
 * ID: 277271
 * Personalization Row Number: 1
 */
public final class Theme {

    /** The main pharmacy blue: header, primary buttons, headings. */
    public static final Color BLUE = new Color(0, 94, 184);

    /** A darker blue for the header's selected item and for pressed buttons. */
    public static final Color DARK_BLUE = new Color(0, 61, 130);

    /** A very light blue for the status bar and selected-row highlights. */
    public static final Color LIGHT_BLUE = new Color(232, 241, 251);

    /** The light grey-blue of every border line. */
    public static final Color BORDER = new Color(205, 217, 232);

    /** Every second row of a list, so long lists are easy to follow. */
    public static final Color STRIPE = new Color(247, 250, 254);

    /** Ordinary text. */
    public static final Color TEXT = new Color(33, 37, 41);

    /** Labels and secondary text. */
    public static final Color MUTED = new Color(95, 106, 120);

    /** Errors and actions that delete something. */
    public static final Color RED = new Color(198, 40, 40);

    /** The low-stock warning bar: background and text. */
    public static final Color WARNING_BACKGROUND = new Color(255, 244, 229);
    public static final Color WARNING_TEXT = new Color(150, 75, 0);

    /** The fonts. Logical font names work on every computer. (SansSerif) */
    public static final Font BASE_FONT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BOLD_FONT = new Font("SansSerif", Font.BOLD, 13);
    public static final Font HEADING_FONT = new Font("SansSerif", Font.BOLD, 15);
    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 19);
    public static final Font BIG_NUMBER_FONT = new Font("SansSerif", Font.BOLD, 26);

    // not meant to be created, everything here is static
    private Theme() {
    }

    /**
     * Sets the defaults that every Swing component reads when it is created, so
     * panels, dialogs, fields and menus are white with blue accents without styling
     * each one by hand. Must be called before any component is built.
     */
    public static void apply() {
        Border fieldBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(5, 7, 5, 7));

        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Label.font", BASE_FONT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("TextField.font", BASE_FONT);
        UIManager.put("TextField.border", new BorderUIResource(fieldBorder));
        UIManager.put("TextField.selectionBackground", LIGHT_BLUE);
        UIManager.put("ComboBox.font", BASE_FONT);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.buttonBackground", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", BLUE);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("CheckBox.font", BASE_FONT);
        UIManager.put("CheckBox.background", Color.WHITE);
        UIManager.put("List.font", BASE_FONT);
        UIManager.put("Button.font", BOLD_FONT);
        UIManager.put("Button.select", DARK_BLUE);
        UIManager.put("ScrollPane.background", Color.WHITE);
        UIManager.put("Viewport.background", Color.WHITE);
        UIManager.put("MenuBar.background", Color.WHITE);
        UIManager.put("MenuBar.gradient", null);                 // a flat, white menu bar
        UIManager.put("MenuBar.borderColor", BORDER);
        UIManager.put("Menu.font", BASE_FONT);
        UIManager.put("MenuItem.font", BASE_FONT);
        UIManager.put("Menu.selectionBackground", LIGHT_BLUE);
        UIManager.put("MenuItem.selectionBackground", LIGHT_BLUE);
        UIManager.put("MenuItem.acceleratorForeground", MUTED);
    }

    /**
     * A filled blue button for the main action on a screen.
     *
     * @param text the button's label
     * @return the styled button
     */
    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        finishButton(button);
        return button;
    }

    /**
     * A white button with a blue outline, for the other actions.
     *
     * @param text the button's label
     * @return the styled button
     */
    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(Color.WHITE);
        button.setForeground(BLUE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BLUE),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        finishButton(button);
        return button;
    }

    /**
     * A white button with a red outline, for actions that delete something.
     *
     * @param text the button's label
     * @return the styled button
     */
    public static JButton dangerButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(Color.WHITE);
        button.setForeground(RED);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RED),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        finishButton(button);
        return button;
    }

    /**
     * What every button shares: flat, no dotted focus box, and a hand pointer.
     *
     * @param button the button to finish
     */
    private static void finishButton(JButton button) {
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /**
     * A white panel with a thin border, a blue heading and padding,
     * holding one section of a screen.
     *
     * @param title   the heading shown at the top of the card
     * @param content what goes inside
     * @return the finished card
     */
    public static JPanel card(String title, JComponent content) {
        JLabel heading = new JLabel(title);
        heading.setFont(HEADING_FONT);
        heading.setForeground(BLUE);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        card.add(heading, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    /**
     * A grey label for the left-hand column of a form.
     *
     * @param text the label's text
     * @return the styled label
     */
    public static JLabel formLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        return label;
    }

    /**
     * Puts a list in a scroll pane with no border of its own, so it sits cleanly
     * inside a card.
     *
     * @param list the list to wrap
     * @return the scroll pane
     */
    public static JScrollPane scroll(JList<?> list) {
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        return scroll;
    }

    /**
     * Gives a list roomy, striped rows, with the selected row in blue. If numbered
     * is true, each row starts with its position: 1, 2, 3...
     *
     * A renderer is the object a JList asks "how should this row look?". We extend
     * the default one and override its single method.
     *
     * @param list     the list to style
     * @param numbered true to show each row's position
     */
    public static void styleList(JList<?> list, boolean numbered) {
        list.setFixedCellHeight(32);
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel row = (JLabel) super.getListCellRendererComponent(l, value, index, isSelected, cellHasFocus);
                if (numbered) {
                    row.setText((index + 1) + ".   " + value);
                }
                row.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (isSelected) {
                    row.setBackground(BLUE);
                    row.setForeground(Color.WHITE);
                } else if (index % 2 == 0) {
                    row.setBackground(Color.WHITE);
                    row.setForeground(TEXT);
                } else {
                    row.setBackground(STRIPE);
                    row.setForeground(TEXT);
                }
                return row;
            }
        });
    }
}
