package gui;

import java.awt.*;
import javax.swing.*;

import model.Medicine;
import model.OneOffPrescription;
import model.Prescription;
import model.RepeatPrescription;
import store.Pharmacy;

/**
 * The counter screen: customers hand in prescriptions, join the waiting list, and
 * are served strictly in arrival order
 *
 * Name: Aikaterini Balanika
 * ID: 277271
 * Personalization Row Number: 1
 */
public class CounterPanel extends JPanel {

    /** The two kinds of prescription, as shown in the drop-down. */
    private static final String ONE_OFF = "One-off";
    private static final String REPEAT = "Repeat";

    /** The pharmacy whose waiting list is shown. */
    private final Pharmacy pharmacy;

    /** The main window, for messages and redrawing. */
    private final PharmacyWindow window;

    // The form. Fields, not local variables, because the listeners read them later
    private final JTextField patientField = new JTextField(15);
    private final JTextField doctorField = new JTextField(15);
    private final JComboBox<String> medicineBox = new JComboBox<>();   // "CODE - name"
    private final JTextField quantityField = new JTextField(5);
    private final JComboBox<String> kindBox = new JComboBox<>(new String[] {ONE_OFF, REPEAT});
    private final JTextField refillsField = new JTextField(5);

    /** The data the waiting list shows. refresh() refills it from the pharmacy. */
    private final DefaultListModel<Prescription> waitingModel = new DefaultListModel<>();

    /** Who is at the front of the line. */
    private final JLabel nextLabel = new JLabel();

    /**
     * Builds the counter screen.
     *
     * @param pharmacy the pharmacy to work on
     * @param window   the main window
     */
    public CounterPanel(Pharmacy pharmacy, PharmacyWindow window) {
        this.pharmacy = pharmacy;
        this.window = window;

        // the form: labels WEST, fields CENTER, so they line up
        JPanel labels = new JPanel(new GridLayout(0, 1, 0, 10));
        labels.add(Theme.formLabel("Patient name"));
        labels.add(Theme.formLabel("Doctor"));
        labels.add(Theme.formLabel("Medicine"));
        labels.add(Theme.formLabel("Quantity"));
        labels.add(Theme.formLabel("Kind"));
        labels.add(Theme.formLabel("Refills (repeat only)"));

        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 10));
        fields.add(patientField);
        fields.add(doctorField);
        fields.add(medicineBox);
        fields.add(quantityField);
        fields.add(kindBox);
        fields.add(refillsField);

        JPanel form = new JPanel(new BorderLayout(14, 0));
        form.add(labels, BorderLayout.WEST);
        form.add(fields, BorderLayout.CENTER);

        JButton handInButton = Theme.primaryButton("Hand in prescription");
        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        formButtons.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        formButtons.add(handInButton);

        JPanel formArea = new JPanel(new BorderLayout());
        formArea.add(form, BorderLayout.CENTER);
        formArea.add(formButtons, BorderLayout.SOUTH);

        // north of a holder, so the card keeps its natural height instead of stretching
        JPanel entryHolder = new JPanel(new BorderLayout());
        entryHolder.add(Theme.card("New customer", formArea), BorderLayout.NORTH);
        entryHolder.setPreferredSize(new Dimension(400, 0));

        // the waiting list, numbered so everyone can see their place
        JList<Prescription> waitingList = new JList<>(waitingModel);
        Theme.styleList(waitingList, true);

        nextLabel.setFont(Theme.BOLD_FONT);
        nextLabel.setForeground(Theme.DARK_BLUE);
        JButton serveButton = Theme.primaryButton("Serve next customer");
        JPanel bottom = new JPanel(new BorderLayout(10, 0));
        bottom.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        bottom.add(nextLabel, BorderLayout.CENTER);
        bottom.add(serveButton, BorderLayout.EAST);

        JPanel waitingArea = new JPanel(new BorderLayout());
        waitingArea.add(Theme.scroll(waitingList), BorderLayout.CENTER);
        waitingArea.add(bottom, BorderLayout.SOUTH);

        setLayout(new BorderLayout(14, 0));
        add(entryHolder, BorderLayout.WEST);
        add(Theme.card("Waiting list  -  served in arrival order", waitingArea), BorderLayout.CENTER);

        // the listeners
        handInButton.addActionListener(e -> onHandIn());
        quantityField.addActionListener(e -> onHandIn());
        serveButton.addActionListener(e -> onServeNext());
        kindBox.addItemListener(e -> updateRefillsField());
        updateRefillsField();
    }

    // the refills box only makes sense for a repeat prescription
    private void updateRefillsField() {
        if (REPEAT.equals(kindBox.getSelectedItem())) {
            refillsField.setEnabled(true);
        } else {
            refillsField.setText("");
            refillsField.setEnabled(false);
        }
    }

    /**
     * The hand in: read, check, ask the pharmacy, refresh
     * The model's own checks come back as IllegalArgumentException,
     * and their messages are shown as they are.
     */
    private void onHandIn() {
        // the drop-down shows "CODE - name", so the code is the part before " - "
        String choice = (String) medicineBox.getSelectedItem();
        if (choice == null) {
            window.showMessage("Add a medicine first (View > Medicines and stock).", true);
            return;
        }
        Medicine medicine = pharmacy.findMedicine(choice.split(" - ")[0]);

        // check what the window must check itself: that the numbers are numbers
        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException ex) {
            window.showMessage("Quantity must be a whole number.", true);
            return;
        }
        int refills = 0;
        boolean isRepeat = REPEAT.equals(kindBox.getSelectedItem());
        if (isRepeat) {
            try {
                refills = Integer.parseInt(refillsField.getText().trim());
            } catch (NumberFormatException ex) {
                window.showMessage("Refills must be a whole number.", true);
                return;
            }
        }

        // ask the model; it checks everything else
        Prescription prescription;
        try {
            if (isRepeat) {
                prescription = new RepeatPrescription(patientField.getText(), medicine,
                        quantity, doctorField.getText(), refills);
            } else {
                prescription = new OneOffPrescription(patientField.getText(), medicine,
                        quantity, doctorField.getText());
            }
            pharmacy.handIn(prescription);
        } catch (IllegalArgumentException ex) {
            window.showMessage(ex.getMessage(), true);
            // what was typed stays in the boxes
            return;
        }

        // refresh and clear the form for the next customer
        window.showMessage(prescription.getPatientName() + " joined the waiting list, position "
                + pharmacy.getWaitingCount() + ".", false);
        patientField.setText("");
        quantityField.setText("");
        refillsField.setText("");
        window.refreshAll();
    }

    /**
     * Serves the customer at the front of the waiting list. Public, because the
     * Counter menu reaches the same action.
     */
    public void onServeNext() {
        String result = pharmacy.serveNext();
        if (result.startsWith("Served")) {
            window.showMessage(result, false);
        } else {
            window.showMessage(result, true);
        }
        window.refreshAll();
    }

    // refills the waiting list, the "next" line and the medicine drop-down from the pharmacy.
    public void refresh() {
        waitingModel.clear();
        for (Prescription p : pharmacy.getWaiting()) {
            waitingModel.addElement(p);
        }

        Prescription next = pharmacy.getNextWaiting();
        if (next == null) {
            nextLabel.setText("Nobody is waiting.");
        } else {
            nextLabel.setText("Next:  " + next.getPatientName());
        }

        // keep the medicine that was chosen, if it is still there
        String chosen = (String) medicineBox.getSelectedItem();
        medicineBox.removeAllItems();
        for (Medicine m : pharmacy.getMedicines()) {
            medicineBox.addItem(m.getCode() + " - " + m.getName());
        }
        if (chosen != null) {
            medicineBox.setSelectedItem(chosen);
        }
    }
}
