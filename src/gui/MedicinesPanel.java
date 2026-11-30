package gui;

import java.awt.*;

import java.util.List;

import javax.swing.*;

import model.DosageType;
import model.Medicine;
import model.OverTheCounterMedicine;
import store.Pharmacy;
import store.PharmacyReport;

/**
 * The medicines screen: adding, restocking and removing medicines, selling
 * over-the-counter medicines without a prescription, and the low-stock warning.
 * Over-the-counter sales and the stock warning are the extra functionality of my
 * own choice.
 *
 * Name: Aikaterini Balanika
 * ID: 277271
 * Personalization Row Number: 1
 */
public class MedicinesPanel extends JPanel {

    //a medicine with fewer units than this is reported as low
    private static final int LOW_STOCK_LIMIT = 10;

    //the pharmacy whose medicines are shown
    private final Pharmacy pharmacy;

    // the main window, for messages, questions and redrawing
    private final PharmacyWindow window;

    // the form for a new medicine
    private final JTextField codeField = new JTextField(10);
    private final JTextField nameField = new JTextField(15);
    private final JComboBox<DosageType> typeBox = new JComboBox<>(DosageType.values());
    private final JTextField priceField = new JTextField(6);
    private final JTextField stockField = new JTextField(6);
    private final JCheckBox otcBox = new JCheckBox("Sold without a prescription");
    private final JTextField maxPerSaleField = new JTextField(6);

    // the data the medicines list shows
    private final DefaultListModel<Medicine> medicinesModel = new DefaultListModel<>();
    private final JList<Medicine> medicinesList = new JList<>(medicinesModel);

    // the low stock warning
    private final JLabel lowStockLabel = new JLabel();

    /**
     * Builds the medicines screen.
     *
     * @param pharmacy the pharmacy to work on
     * @param window   the main window
     */
    public MedicinesPanel(Pharmacy pharmacy, PharmacyWindow window) {
        this.pharmacy = pharmacy;
        this.window = window;

        // the form, labels WEST, fields CENTER
        JPanel labels = new JPanel(new GridLayout(0, 1, 0, 6));
        labels.add(new JLabel("Code:"));
        labels.add(new JLabel("Name:"));
        labels.add(new JLabel("Dosage type:"));
        labels.add(new JLabel("Price per unit (EUR):"));
        labels.add(new JLabel("Units in stock:"));
        labels.add(new JLabel("Over the counter:"));
        labels.add(new JLabel("Most per sale:"));

        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 6));
        fields.add(codeField);
        fields.add(nameField);
        fields.add(typeBox);
        fields.add(priceField);
        fields.add(stockField);
        fields.add(otcBox);
        fields.add(maxPerSaleField);

        JPanel form = new JPanel(new BorderLayout(10, 0));
        form.add(labels, BorderLayout.WEST);
        form.add(fields, BorderLayout.CENTER);

        JButton addButton = new JButton("Add medicine");
        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formButtons.add(addButton);

        JPanel entry = new JPanel(new BorderLayout(0, 6));
        entry.setBorder(BorderFactory.createTitledBorder("New medicine"));
        entry.add(form, BorderLayout.CENTER);
        entry.add(formButtons, BorderLayout.SOUTH);

        // north of a holder, so the form keeps its natural height instead of stretching
        JPanel entryHolder = new JPanel(new BorderLayout());
        entryHolder.add(entry, BorderLayout.NORTH);

        // the list, with the actions on the selected medicine underneath
        medicinesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane medicinesScroll = new JScrollPane(medicinesList);
        medicinesScroll.setBorder(BorderFactory.createTitledBorder("Medicines"));

        JButton restockButton = new JButton("Restock selected");
        JButton sellButton = new JButton("Sell over the counter");
        JButton removeButton = new JButton("Remove selected");
        JPanel listButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        listButtons.add(restockButton);
        listButtons.add(sellButton);
        listButtons.add(removeButton);

        JPanel listArea = new JPanel(new BorderLayout(0, 6));
        listArea.add(medicinesScroll, BorderLayout.CENTER);
        listArea.add(listButtons, BorderLayout.SOUTH);

        setLayout(new BorderLayout(6, 6));
        add(entryHolder, BorderLayout.WEST);
        add(listArea, BorderLayout.CENTER);
        add(lowStockLabel, BorderLayout.SOUTH);

        // the listeners
        addButton.addActionListener(e -> onAdd());
        restockButton.addActionListener(e -> onRestock());
        sellButton.addActionListener(e -> onSell());
        removeButton.addActionListener(e -> onRemove());
        otcBox.addItemListener(e -> updateMaxPerSaleField());   // Lesson 15, section 5.1
        updateMaxPerSaleField();
    }

    // the limit per sale only makes sense for an over the counter medicine
    private void updateMaxPerSaleField() {
        if (otcBox.isSelected()) {
            maxPerSaleField.setEnabled(true);
        } else {
            maxPerSaleField.setText("");
            maxPerSaleField.setEnabled(false);
        }
    }

    // Add: read, check the numbers, ask the pharmacy, refresh
    private void onAdd() {
        double price;
        try {
            price = Double.parseDouble(priceField.getText().trim());
        } catch (NumberFormatException ex) {
            window.showMessage("Price must be a number, e.g. 0.45", true);
            return;
        }
        int stock;
        try {
            stock = Integer.parseInt(stockField.getText().trim());
        } catch (NumberFormatException ex) {
            window.showMessage("Units in stock must be a whole number.", true);
            return;
        }
        int maxPerSale = 0;
        if (otcBox.isSelected()) {
            try {
                maxPerSale = Integer.parseInt(maxPerSaleField.getText().trim());
            } catch (NumberFormatException ex) {
                window.showMessage("Most per sale must be a whole number.", true);
                return;
            }
        }

        Medicine medicine;
        try {
            DosageType type = (DosageType) typeBox.getSelectedItem();
            if (otcBox.isSelected()) {
                medicine = new OverTheCounterMedicine(codeField.getText(), nameField.getText(),
                        type, price, stock, maxPerSale);
            } else {
                medicine = new Medicine(codeField.getText(), nameField.getText(), type, price, stock);
            }
            pharmacy.addMedicine(medicine);
        } catch (IllegalArgumentException ex) {
            window.showMessage(ex.getMessage(), true);
            return;
        }

        window.showMessage("Added " + medicine.getName() + ".", false);
        codeField.setText("");
        nameField.setText("");
        priceField.setText("");
        stockField.setText("");
        otcBox.setSelected(false);
        window.refreshAll();
    }

    // on restock asks how many units arrived and adds them to the selected medicine
    private void onRestock() {
        Medicine chosen = medicinesList.getSelectedValue();
        if (chosen == null) {
            window.showMessage("Select a medicine to restock first.", true);
            return;
        }
        String answer = window.ask("How many units of " + chosen.getName() + " arrived?");
        if (answer == null) {
            // cancel pressed
            return;
        }
        try {
            pharmacy.restock(chosen.getCode(), Integer.parseInt(answer.trim()));
        } catch (NumberFormatException ex) {
            window.showMessage("The delivery must be a whole number.", true);
            return;
        } catch (IllegalArgumentException ex) {
            window.showMessage(ex.getMessage(), true);
            return;
        }
        window.showMessage(chosen.getName() + " now has " + chosen.getStock() + " in stock.", false);
        window.refreshAll();
    }

    // sell over the counter: only for medicines that need no prescription
    private void onSell() {
        Medicine chosen = medicinesList.getSelectedValue();
        if (chosen == null) {
            window.showMessage("Select an over-the-counter medicine first.", true);
            return;
        }
        if (chosen.requiresPrescription()) {
            window.showMessage(chosen.getName() + " needs a prescription: use the Counter screen.", true);
            return;
        }
        String answer = window.ask("How many units of " + chosen.getName() + "?");
        if (answer == null) {
            return;
        }
        String result;
        try {
            result = pharmacy.sellOverTheCounter(chosen.getCode(), Integer.parseInt(answer.trim()));
        } catch (NumberFormatException ex) {
            window.showMessage("The quantity must be a whole number.", true);
            return;
        } catch (IllegalArgumentException ex) {
            window.showMessage(ex.getMessage(), true);
            return;
        }
        if (result.startsWith("Sold")) {
            window.showMessage(result, false);
        } else {
            window.showMessage(result, true);
        }
        window.refreshAll();
    }

    // on remove asks first, and the pharmacy refuses a medicine that is still in use
    private void onRemove() {
        Medicine chosen = medicinesList.getSelectedValue();
        if (chosen == null) {
            window.showMessage("Select a medicine to remove first.", true);
            return;
        }
        if (!window.confirm("Remove " + chosen.getName() + "?", "Remove medicine")) {
            return;
        }
        try {
            pharmacy.removeMedicine(chosen.getCode());
        } catch (IllegalArgumentException ex) {
            window.showMessage(ex.getMessage(), true);
            return;
        }
        window.showMessage("Removed " + chosen.getName() + ".", false);
        window.refreshAll();
    }

    // refills the list and the low-stock warning from the pharmacy
    public void refresh() {
        medicinesModel.clear();
        for (Medicine m : pharmacy.getMedicines()) {
            medicinesModel.addElement(m);
        }

        PharmacyReport report = new PharmacyReport(pharmacy.getRecords(), pharmacy.getMedicines());
        List<Medicine> low = report.lowStock(LOW_STOCK_LIMIT);
        if (low.isEmpty()) {
            lowStockLabel.setText(" Stock: every medicine has at least " + LOW_STOCK_LIMIT + " units.");
        } else {
            String text = " Low stock, order soon:";
            for (Medicine m : low) {
                text = text + "   " + m.getName() + " (" + m.getStock() + ")";
            }
            lowStockLabel.setText(text);
        }
    }
}
