package gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import store.Pharmacy;

/**
 * The application's main window: the menu bar, the three screens and the message
 * line. It holds no data of its own: everything it shows comes from the Pharmacy,
 * and every change goes through the Pharmacy's methods.
 *
 * Name: Aikaterini Balanika
 * ID: 277271
 * Personalization Row Number: 1
 */

public class PharmacyWindow {

    // The names of the three screens in the CardLayout deck.
    private static final String COUNTER = "counter";
    private static final String RECORDS = "records";
    private static final String MEDICINES = "medicines";

    // The pharmacy, the only place the data lives.
    private final Pharmacy pharmacy;

    // The window itself
    private final JFrame frame = new JFrame();

    // Shows one screen at a time
    private final CardLayout deck = new CardLayout();

    // Holds the three screens
    private final JPanel cards = new JPanel(deck);

    // The one line at the bottom where every message appears
    private final JLabel statusLabel = new JLabel(" ");

    // The navigation buttons in the blue header, one per screen
    private final JButton counterNav = new JButton("Counter");
    private final JButton recordsNav = new JButton("Records");
    private final JButton medicinesNav = new JButton("Medicines");

    // The live "3 waiting" count in the header
    private final JLabel waitingBadge = new JLabel();

    // The three screens
    private final CounterPanel counterPanel;
    private final RecordsPanel recordsPanel;
    private final MedicinesPanel medicinesPanel;

    /**
     * Builds the window and loads the data from the default file. Starting the
     * program is the instruction to load
     */
    public PharmacyWindow() {
        pharmacy = new Pharmacy();
        boolean loaded = pharmacy.load(Pharmacy.DEFAULT_FILE);

        counterPanel = new CounterPanel(pharmacy, this);
        recordsPanel = new RecordsPanel(pharmacy, this);
        medicinesPanel = new MedicinesPanel(pharmacy, this);

        cards.add(counterPanel, COUNTER);
        cards.add(recordsPanel, RECORDS);
        cards.add(medicinesPanel, MEDICINES);

        // White space around the screens, so nothing touches the window's edge
        cards.setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 14));

        // The status bar: light blue, along the bottom
        statusLabel.setFont(Theme.BASE_FONT);
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(Theme.LIGHT_BLUE);
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        statusBar.add(statusLabel, BorderLayout.CENTER);

        frame.setJMenuBar(buildMenuBar());               // setJMenuBar, not add
        frame.setLayout(new BorderLayout());
        frame.add(buildHeader(), BorderLayout.NORTH);
        frame.add(cards, BorderLayout.CENTER);
        frame.add(statusBar, BorderLayout.SOUTH);

        // Closing is our decision, so we can ask about unsaved work first
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                onExit();
            }
        });

        frame.setSize(1060, 680);
        frame.setMinimumSize(new Dimension(900, 600));
        frame.setLocationRelativeTo(null);
        showScreen(COUNTER);

        if (loaded) {
            showMessage("Loaded " + pharmacy.getFile() + ".", false);
        } else {
            showMessage("Could not read " + Pharmacy.DEFAULT_FILE + ". Starting with no data.", true);
        }
    }

    /** Makes the window appear. */
    public void show() {
        frame.setVisible(true);
    }

    /**
     * Builds the blue header: the application's name on the left, the three
     * navigation buttons in the middle and the waiting count on the right.
     * The navigation buttons are a third way to reach the screens, after the
     * View menu and its shortcuts.
     *
     * @return the finished header
     */
    private JPanel buildHeader() {
        JLabel title = new JLabel("Pharmacy Prescription Counter");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Color.WHITE);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        nav.setOpaque(false);                            // let the blue show through
        for (JButton button : new JButton[] {counterNav, recordsNav, medicinesNav}) {
            button.setFocusPainted(false);
            button.setOpaque(true);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            nav.add(button);
        }
        counterNav.addActionListener(e -> showScreen(COUNTER));
        recordsNav.addActionListener(e -> showScreen(RECORDS));
        medicinesNav.addActionListener(e -> showScreen(MEDICINES));

        waitingBadge.setFont(Theme.BOLD_FONT);
        waitingBadge.setForeground(Theme.BLUE);
        waitingBadge.setBackground(Color.WHITE);
        waitingBadge.setOpaque(true);
        waitingBadge.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));

        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setBackground(Theme.BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        header.add(title, BorderLayout.WEST);
        header.add(nav, BorderLayout.CENTER);
        header.add(waitingBadge, BorderLayout.EAST);
        return header;
    }

    /**
     * Shows which screen is open: its navigation button turns white with blue
     * text, the other two stay blue.
     *
     * @param active the button of the screen that is now showing
     */
    private void highlightNav(JButton active) {
        for (JButton button : new JButton[] {counterNav, recordsNav, medicinesNav}) {
            if (button == active) {
                button.setBackground(Color.WHITE);
                button.setForeground(Theme.BLUE);
                button.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
            } else {
                button.setBackground(Theme.DARK_BLUE);
                button.setForeground(Color.WHITE);
                button.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
            }
        }
    }

    /**
     * Builds File, View, Counter and Help, with mnemonics and shortcuts.
     * Every item is one line that calls a method which already exists.
     *
     * @return the finished menu bar
     */
    private JMenuBar buildMenuBar() {
        int shortcut = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();   // Ctrl, or Cmd on a Mac

        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        JMenuItem openItem = new JMenuItem("Open...");
        openItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, shortcut));
        openItem.addActionListener(e -> onOpen());
        JMenuItem saveItem = new JMenuItem("Save");
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, shortcut));
        saveItem.addActionListener(e -> onSave());
        JMenuItem saveAsItem = new JMenuItem("Save As...");
        saveAsItem.addActionListener(e -> onSaveAs());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> onExit());
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu viewMenu = new JMenu("View");
        viewMenu.setMnemonic(KeyEvent.VK_V);
        JMenuItem counterItem = new JMenuItem("Counter (waiting list)");
        counterItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_1, shortcut));
        counterItem.addActionListener(e -> showScreen(COUNTER));
        JMenuItem recordsItem = new JMenuItem("Records and statistics");
        recordsItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_2, shortcut));
        recordsItem.addActionListener(e -> showScreen(RECORDS));
        JMenuItem medicinesItem = new JMenuItem("Medicines and stock");
        medicinesItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_3, shortcut));
        medicinesItem.addActionListener(e -> showScreen(MEDICINES));
        viewMenu.add(counterItem);
        viewMenu.add(recordsItem);
        viewMenu.add(medicinesItem);

        JMenu counterMenu = new JMenu("Counter");
        counterMenu.setMnemonic(KeyEvent.VK_C);
        JMenuItem serveItem = new JMenuItem("Serve next customer");
        serveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, shortcut));
        serveItem.addActionListener(e -> counterPanel.onServeNext());
        counterMenu.add(serveItem);

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic(KeyEvent.VK_H);
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> onAbout());
        helpMenu.add(aboutItem);

        JMenuBar bar = new JMenuBar();
        bar.add(fileMenu);
        bar.add(viewMenu);
        bar.add(counterMenu);
        bar.add(Box.createHorizontalGlue());               // pushes Help to the right
        bar.add(helpMenu);
        return bar;
    }

    /**
     * Brings one screen to the front.
     *
     * @param name COUNTER, RECORDS or MEDICINES
     */
    private void showScreen(String name) {
        refreshAll();
        deck.show(cards, name);
        if (name.equals(COUNTER)) {
            highlightNav(counterNav);
        } else if (name.equals(RECORDS)) {
            highlightNav(recordsNav);
        } else {
            highlightNav(medicinesNav);
        }
    }

    /**
     * Redraws every screen from the Pharmacy, and the title bar. Rebuilding from the
     * real data means the screen can never drift out of step with it.
     */
    public void refreshAll() {
        counterPanel.refresh();
        recordsPanel.refresh();
        medicinesPanel.refresh();

        // The asterisk is the whole "unsaved work" story
        String title = "Pharmacy Prescription Counter -- " + pharmacy.getFile().getFileName();
        if (pharmacy.isChanged()) {
            title = title + " *";
        }
        frame.setTitle(title);

        int waiting = pharmacy.getWaitingCount();
        if (waiting == 1) {
            waitingBadge.setText("1 customer waiting");
        } else {
            waitingBadge.setText(waiting + " customers waiting");
        }
    }

    /**
     * Shows a message on the line at the bottom: errors in red, everything else in black.
     *
     * @param text    the message
     * @param isError true for a problem the user must fix
     */
    public void showMessage(String text, boolean isError) {
        statusLabel.setText(text);
        if (isError) {
            statusLabel.setForeground(Theme.RED);

            // A larger, red message inside the dialog, so it is easy to read
            JLabel message = new JLabel(text);
            message.setFont(Theme.HEADING_FONT);
            message.setForeground(Theme.RED);
            message.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 12));
            JOptionPane.showMessageDialog(frame, message, "Please check", JOptionPane.WARNING_MESSAGE);
        } else {
            statusLabel.setForeground(Theme.DARK_BLUE);
        }
    }

    /**
     * Asks the user a yes/no question in a dialog.
     *
     * @param question the question
     * @param title    the dialog's title
     * @return true if the user answered Yes
     */
    public boolean confirm(String question, String title) {
        int answer = JOptionPane.showConfirmDialog(frame, question, title, JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Asks the user to type something in a small dialog.
     *
     * @param question the question
     * @return what was typed, or null if the user pressed Cancel
     */
    public String ask(String question) {
        return JOptionPane.showInputDialog(frame, question);
    }

    /**
     * Builds a file chooser that starts in the data folder and shows only CSV files.
     * One method, used by both Open and Save As.
     *
     * @param title the chooser's title
     * @return the configured chooser
     */
    private JFileChooser chooser(String title) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle(title);
        File dataFolder = Pharmacy.DEFAULT_FILE.getParent().toFile();
        if (dataFolder.exists()) {
            fc.setCurrentDirectory(dataFolder);
        }
        fc.setFileFilter(new FileNameExtensionFilter("Pharmacy data (*.csv)", "csv"));
        fc.setAcceptAllFileFilterUsed(false);
        return fc;
    }

    // File > Open: asks about unsaved work, then loads the chosen file.
    private void onOpen() {
        if (!confirmDiscard("Open")) {
            return;
        }
        JFileChooser fc = chooser("Open pharmacy data");
        if (fc.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) {
            return;                                         // test the int first
        }
        Path chosen = fc.getSelectedFile().toPath();
        if (pharmacy.load(chosen)) {
            showMessage("Opened " + chosen.getFileName() + ".", false);
        } else {
            JOptionPane.showMessageDialog(frame, "Could not read " + chosen.getFileName() + ".",
                    "Open failed", JOptionPane.ERROR_MESSAGE);
        }
        refreshAll();
    }

    // File > Save: saves to the current file
    private void onSave() {
        if (pharmacy.save(pharmacy.getFile())) {
            showMessage("Saved to " + pharmacy.getFile() + ".", false);
        } else {
            JOptionPane.showMessageDialog(frame, "Could not save to " + pharmacy.getFile() + ".",
                    "Save failed", JOptionPane.ERROR_MESSAGE);
        }
        refreshAll();
    }

    // File > Save As: suggests a name, adds .csv, asks before overwriting.
    private void onSaveAs() {
        JFileChooser fc = chooser("Save pharmacy data as");
        fc.setSelectedFile(new File("pharmacy.csv"));
        if (fc.showSaveDialog(frame) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path chosen = fc.getSelectedFile().toPath();
        if (!chosen.toString().toLowerCase().endsWith(".csv")) {
            chosen = Path.of(chosen.toString() + ".csv");
        }
        if (Files.exists(chosen)) {
            int answer = JOptionPane.showConfirmDialog(frame,
                    chosen.getFileName() + " already exists.\nReplace it?",
                    "File exists", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        if (pharmacy.save(chosen)) {
            showMessage("Saved to " + chosen + ".", false);
        } else {
            JOptionPane.showMessageDialog(frame, "Could not save to " + chosen.getFileName() + ".",
                    "Save failed", JOptionPane.ERROR_MESSAGE);
        }
        refreshAll();
    }

    /**
     * Before throwing data away, asks whether to save it first. Used by Open and Exit.
     *
     * @param action the name of what is about to happen, for the dialog's title
     * @return true if it is safe to carry on
     */
    private boolean confirmDiscard(String action) {
        if (!pharmacy.isChanged()) {
            return true;
        }
        int answer = JOptionPane.showConfirmDialog(frame,
                "There are unsaved changes.\nSave them first?",
                action, JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            onSave();
            if (pharmacy.isChanged()) {
                return false;                               // the save failed: do not carry on
            } else {
                return true;
            }
        } else if (answer == JOptionPane.NO_OPTION) {
            return true;
        } else {
            return false;                                   // Cancel, or the dialog was closed
        }
    }

    /** File > Exit and the window's X: ask first, then close */
    private void onExit() {
        if (pharmacy.getWaitingCount() > 0) {
            boolean leave = confirm(pharmacy.getWaitingCount()
                    + " customer(s) are still waiting, and the waiting list is not saved.\n"
                    + "Close the pharmacy anyway?", "Customers waiting");
            if (!leave) {
                return;
            }
        }
        if (!confirmDiscard("Exit")) {
            return;
        }
        frame.dispose();
        System.exit(0);
    }

    /** Help > About: who wrote it, and what the personalisation row requires. */
    private void onAbout() {
        JOptionPane.showMessageDialog(frame,
                "Pharmacy Prescription Counter\n\n"
                        + "Aikaterini Melitini Balanika, ID 277271\n"
                        + "ITC 3287, Fall 2026\n\n"
                        + "Waiting list served in arrival order.\n"
                        + "Prices include an 8% dispensing fee.",
                "About", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Starts the application. The window is built on Swing's own thread.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // The colours and fonts must be set before ANY component is created,
            // including the ones built as fields of PharmacyWindow
            Theme.apply();
            PharmacyWindow window = new PharmacyWindow();
            window.show();
        });
    }
}
