package gui;

import java.awt.*;

import java.util.List;
import java.util.Map;

import javax.swing.*;

import model.DosageType;
import model.Prescription;
import model.RepeatPrescription;
import store.Pharmacy;
import store.PharmacyReport;

/**
 * The records screen: every dispensed prescription, with searching, filtering and
 * sorting, and the statistic required by personalisation row 1 (the average paid per
 * prescription). All of the searching and arithmetic is done by PharmacyReport's
 * stream pipelines; this screen only shows the answers.
 *
 * Name: Aikaterini Balanika
 * ID: 277271
 * Personalization Row Number: 1
 */
public class RecordsPanel extends JPanel {

    // the first choice in the type filter
    private static final String ALL_TYPES = "All types";

    // the choices in the sort drop-down
    private static final String ORDER_SERVED = "Order served";
    private static final String MOST_EXPENSIVE = "Most expensive first";
    private static final String PATIENT_A_Z = "Patient A-Z";

    // the pharmacy whose records are shown
    private final Pharmacy pharmacy;

    // the main window, for messages, questions and redrawing
    private final PharmacyWindow window;

    private final JTextField searchField = new JTextField(14);
    private final JComboBox<String> typeBox = new JComboBox<>();
    private final JComboBox<String> sortBox =
            new JComboBox<>(new String[] {ORDER_SERVED, MOST_EXPENSIVE, PATIENT_A_Z});

    // the data the records list shows
    private final DefaultListModel<Prescription> recordsModel = new DefaultListModel<>();
    private final JList<Prescription> recordsList = new JList<>(recordsModel);

    // the statistic shown large, and the same average per dosage type
    private final JLabel averageLabel = new JLabel();
    private final JLabel averageCaption = new JLabel("Average paid per prescription (incl. 8% dispensing fee)");
    private final JLabel byTypeLabel = new JLabel();

    // how many records the search and filter left
    private final JLabel countLabel = new JLabel();

    /**
     * Builds the records screen.
     *
     * @param pharmacy the pharmacy to report on
     * @param window   the main window
     */
    public RecordsPanel(Pharmacy pharmacy, PharmacyWindow window) {
        this.pharmacy = pharmacy;
        this.window = window;

        // the type filter is filled from the enum, so a fifth type would appear by itself
        typeBox.addItem(ALL_TYPES);
        for (DosageType type : DosageType.values()) {
            typeBox.addItem(type.name());
        }

        // the controls across the top
        JButton searchButton = Theme.secondaryButton("Search");
        searchField.setPreferredSize(new Dimension(190, 32));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.add(Theme.formLabel("Patient"));
        controls.add(searchField);
        controls.add(searchButton);
        controls.add(Theme.formLabel("      Dosage type"));
        controls.add(typeBox);
        controls.add(Theme.formLabel("      Sort by"));
        controls.add(sortBox);

        // the records list, with the actions on the selected record underneath
        recordsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.styleList(recordsList, false);

        countLabel.setForeground(Theme.MUTED);
        JButton refillButton = Theme.secondaryButton("Refill selected repeat");
        JButton deleteButton = Theme.dangerButton("Delete selected record");
        JPanel recordButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        recordButtons.add(refillButton);
        recordButtons.add(deleteButton);
        JPanel listBottom = new JPanel(new BorderLayout());
        listBottom.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        listBottom.add(countLabel, BorderLayout.WEST);
        listBottom.add(recordButtons, BorderLayout.EAST);

        JPanel listArea = new JPanel(new BorderLayout());
        listArea.add(controls, BorderLayout.NORTH);
        listArea.add(Theme.scroll(recordsList), BorderLayout.CENTER);
        listArea.add(listBottom, BorderLayout.SOUTH);
        controls.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // the statistic: one big figure, its caption, and the breakdown by type
        averageLabel.setFont(Theme.BIG_NUMBER_FONT);
        averageLabel.setForeground(Theme.BLUE);
        averageCaption.setForeground(Theme.MUTED);
        byTypeLabel.setForeground(Theme.TEXT);
        JPanel stats = new JPanel(new GridLayout(0, 1, 0, 4));
        stats.add(averageLabel);
        stats.add(averageCaption);
        stats.add(byTypeLabel);

        setLayout(new BorderLayout(0, 14));
        add(Theme.card("Dispensed prescriptions", listArea), BorderLayout.CENTER);
        add(Theme.card("Statistic", stats), BorderLayout.SOUTH);

        // every control simply redraws the list with the new choices
        searchButton.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());          // Enter searches too
        typeBox.addActionListener(e -> refresh());
        sortBox.addActionListener(e -> refresh());
        refillButton.addActionListener(e -> onRefill());
        deleteButton.addActionListener(e -> onDelete());
    }

    /**
     * A returning patient hands the SAME repeat prescription in again, for its next
     * refill. It joins the back of the waiting list like everyone else.
     */
    private void onRefill() {
        Prescription chosen = recordsList.getSelectedValue();
        if (chosen == null) {
            window.showMessage("Select a repeat prescription first.", true);
            return;
        }
        if (!(chosen instanceof RepeatPrescription)) {
            window.showMessage("Only a repeat prescription can be refilled.", true);
            return;
        }
        if (pharmacy.getWaiting().contains(chosen)) {
            window.showMessage(chosen.getPatientName() + " is already in the waiting list.", true);
            return;
        }
        try {
            pharmacy.handIn(chosen);
        } catch (IllegalArgumentException ex) {
            // no refills left
            window.showMessage(ex.getMessage(), true);
            return;
        }
        window.showMessage(chosen.getPatientName() + " joined the waiting list for a refill, position "
                + pharmacy.getWaitingCount() + ".", false);
        window.refreshAll();
    }

    // deletes the selected record, after asking
    private void onDelete() {
        Prescription chosen = recordsList.getSelectedValue();
        if (chosen == null) {
            window.showMessage("Select a record to delete first.", true);
            return;
        }
        if (!window.confirm("Delete the record for " + chosen.getPatientName() + "?", "Delete record")) {
            return;
        }
        pharmacy.removeRecord(chosen);
        window.showMessage("Deleted the record for " + chosen.getPatientName() + ".", false);
        window.refreshAll();
    }

    /**
     * Redraws the list: search first, then filter, then sort, each one a
     * PharmacyReport pipeline working on the result of the one before.
     * Then rewrites the statistic.
     */
    public void refresh() {
        // search by patient
        PharmacyReport all = new PharmacyReport(pharmacy.getRecords(), pharmacy.getMedicines());
        List<Prescription> shown = all.searchByPatient(searchField.getText());

        // filter by type
        String typeChoice = (String) typeBox.getSelectedItem();
        if (typeChoice != null && !typeChoice.equals(ALL_TYPES)) {
            DosageType type = DosageType.valueOf(typeChoice);
            shown = new PharmacyReport(shown, pharmacy.getMedicines()).filterByType(type);
        }

        // sort
        String sortChoice = (String) sortBox.getSelectedItem();
        if (MOST_EXPENSIVE.equals(sortChoice)) {
            shown = new PharmacyReport(shown, pharmacy.getMedicines()).sortedByTotal();
        } else if (PATIENT_A_Z.equals(sortChoice)) {
            shown = new PharmacyReport(shown, pharmacy.getMedicines()).sortedByPatient();
        }

        recordsModel.clear();
        for (Prescription p : shown) {
            recordsModel.addElement(p);
        }
        countLabel.setText("Showing " + shown.size() + " of " + pharmacy.getRecords().size() + " records");

        // the statistic, always over ALL records, whatever the search shows
        averageLabel.setText(String.format("%.2f EUR", all.averageTotal()));
        averageCaption.setText("Average paid per prescription (incl. 8% dispensing fee), over all "
                + pharmacy.getRecords().size() + " records");
        Map<DosageType, Double> byType = all.averageTotalByType();
        if (byType.isEmpty()) {
            byTypeLabel.setText("By dosage type: no records yet.");
        } else {
            String text = "By dosage type:";
            for (DosageType type : byType.keySet()) {
                text = text + String.format("     %s  %.2f EUR", type, byType.get(type));
            }
            byTypeLabel.setText(text);
        }
    }
}
