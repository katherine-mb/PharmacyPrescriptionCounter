package store;

import model.Medicine;
import model.OverTheCounterMedicine;
import model.Prescription;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The pharmacy holds the medicines, the dispensed prescriptions and the
 * waiting list, and it is the only class that changes them.
 */
public class Pharmacy {

    //where the fata lives when nothing else is chosen (relative so it works on any computer)
    private static final Path DEFAULT_FILE = Path.of("data", "pharmacy.csv");

    //the first line of the file, for anyone opening it in a spreadsheet
    private static final String HEADER = "kind,details";

    //every medicine, looked up by its code
    private final Map<String, Medicine> medicines = new HashMap<>();

    //every prescription that has been dispensed at least once in the order served
    private final List<Prescription> records = new ArrayList<>();

    // the prescriptions waiting at the counter in arrival order
    private final WaitingList waitingList = new WaitingList();

    /**
     * Adds a medicine to the shelves.
     *
     * @param medicine the medicine to add; must not be null
     * @throws IllegalArgumentException if medicine is null or its code is already used
     */
    public void addMedicine(Medicine medicine) {
        if (medicine == null) {
            throw new IllegalArgumentException("There is no medicine to add.");
        }
        if (medicines.containsKey(medicine.getCode())) {
            throw new IllegalArgumentException("A medicine with code " + medicine.getCode() + " already exists.");
        }
        medicines.put(medicine.getCode(), medicine);
    }

    /**
     * Finds a medicine by its code.
     *
     * @param code the medicine code
     * @return the medicine, or null if no medicine has that code
     */
    public Medicine findMedicine(String code) {
        if (code == null) {
            return null;
        }
        return medicines.get(code.trim());
    }

    /**
     * Removes a medicine from the shelves.
     *
     * @param code the medicine code
     * @return true if a medicine was removed, false if no medicine had that code
     */
    public boolean removeMedicine(String code) {
        if (code == null) {
            return false;
        }
        Medicine removed = medicines.remove(code.trim());
        if (removed == null) {
            return false;
        } else {
            return true;
        }
    }

    /**
     * Returns every medicine, so the window can list them.
     * A new list each time, so changing it cannot change the map.
     *
     * @return a list of all the medicines
     */
    public List<Medicine> getMedicines() {
        return new ArrayList<>(medicines.values());
    }

    /**
     * A customer hands in a prescription and joins the back of the waiting list.
     *
     * @param prescription the prescription, it must not be null and must still be valid
     * @throws IllegalArgumentException if it is null or can no longer be dispensed
     */
    public void handIn(Prescription prescription) {
        if (prescription == null) {
            throw new IllegalArgumentException("There is no prescription to hand in.");
        }
        if (!prescription.canBeDispensed()) {
            throw new IllegalArgumentException("This prescription has already been fully used.");
        }
        waitingList.join(prescription);
    }

    /**
     * Serves the customer at the front of the waiting list.
     *
     * The customer leaves the line either way. If there is not enough stock, the
     * message says so and the pharmacist can order the medicine.
     *
     * @return a message for the pharmacist describing what happened
     */
    public String serveNext() {
        Prescription next = waitingList.serveNext();
        if (next == null) {
            return "Nobody is waiting.";
        }
        if (!next.canBeDispensed()) {
            return next.getPatientName() + ";s prescription has already been fully used.";
        }
        Medicine medicine = next.getMedicine();
        boolean enoughStock = medicine.reduceStock(next.getQuantity());
        if (!enoughStock) {
            return "Not enough " + medicine.getName() + " in stock for " + next.getPatientName() + ": " + medicine.getStock() + " left, " + next.getQuantity() + " needed.";
        }
        next.dispense();
        // a repeat prescription comes back several times, but recorded only once
        if (!records.contains(next)) {
            records.add(next);
        }
        return "Served " + next.getPatientName() + ": " + next.getQuantity() + " x " + medicine.getName() + ", pays " + String.format("%.2f", next.calculateTotal()) + " EUR.";
    }

    /**
     * Looks at who is next, without serving them.
     *
     * @return the next prescription, or null if nobody is waiting
     */
    public Prescription getNextWaiting() {
        return waitingList.peekNext();
    }

    /**
     * Returns the waiting prescriptions, front first.
     *
     * @return a copy of the waiting list in arrival order
     */
    public List<Prescription> getWaiting() {
        return waitingList.getAll();
    }

    /**
     * Returns how many prescriptions are waiting.
     *
     * @return the number waiting
     */
    public int getWaitingCount() {
        return waitingList.size();
    }

    /**
     * Sells an over-the-counter medicine straight away, without a prescription.
     *
     * instanceof first, then the cast, so the cast is safe.
     *
     * @param code     the medicine code
     * @param quantity the number of units wanted
     * @return a message for the pharmacist describing what happened
     * @throws IllegalArgumentException if the code is unknown, the medicine needs a prescription, or the quantity is outside the limit
     */
    public String sellOverTheCounter(String code, int quantity) {
        Medicine medicine = findMedicine(code);
        if (medicine == null) {
            throw new IllegalArgumentException("No medicine has the code " + code + ".");
        }
        if (medicine instanceof OverTheCounterMedicine) {
            OverTheCounterMedicine otc = (OverTheCounterMedicine) medicine;   // safe: we just checked
            if (otc.sell(quantity)) {
                return "Sold " + quantity + " x " + otc.getName() + ", pays "
                        + String.format("%.2f", otc.calculateSalePrice(quantity)) + " EUR.";
            } else {
                return "Not enough " + otc.getName() + " in stock: " + otc.getStock() + " left.";
            }
        } else {
            throw new IllegalArgumentException(medicine.getName() + " needs a prescription.");
        }
    }

    /**
     * Returns the dispensed prescriptions as a read-only view: the window can read
     * them but cannot add or remove any. (Lesson 13, the bookings() method)
     *
     * @return a read-only view of the records
     */
    public List<Prescription> getRecords() {
        return Collections.unmodifiableList(records);
    }

    /**
     * Deletes a record, e.g. one entered by mistake.
     *
     * @param prescription the record to delete
     * @return true if it was deleted, false if it was not in the records
     */
    public boolean removeRecord(Prescription prescription) {
        return records.remove(prescription);
    }


    /**
     * Saves every medicine and every record to one CSV file, replacing what was there.
     * Medicines are written first, because loading a prescription needs its medicine.
     *
     * The waiting list is not saved: the customers in it are standing at the counter,
     * and nobody is waiting once the pharmacy has closed.
     *
     * @param file where to save, like DEFAULT_FILE
     * @return true if it was saved, false if the disk refused
     */
    public boolean save(Path file) {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Medicine medicine : medicines.values()) {
            //otc medicines write their own line
            lines.add(medicine.toCsv());
        }
        for (Prescription prescription : records) {
            //each kind writes its own line
            lines.add(prescription.toCsv());
        }
        try {
            // make the data folder first, files.write will not create it
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.write(file, lines);
            return true;
        } catch (IOException e) {
            System.out.println("Could not save to " + file + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Loads medicines and records from a CSV file, replacing what is held now.
     *
     * A missing file is not an error, on the very first run there is no file yet,
     * so the pharmacy simply starts empty.
     * A bad line is reported and skipped, so it cannot lose the good ones.
     *
     * @param file the file to read
     * @return true if the file was read (or did not exist yet), false if it could not be read
     */
    public boolean load(Path file) {
        if (!Files.exists(file)) {
            System.out.println("  no file yet at " + file + " -- starting empty");
            return true;
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (IOException e) {
            System.out.println("Could not read " + file + ": " + e.getMessage());
            return false;
        }

        // opening a file replaces what was held before
        medicines.clear();
        records.clear();
        waitingList.clear();

        int medicinesLoaded = 0;
        int recordsLoaded = 0;
        // start at 1: line 0 is the header
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) {
                // skip blank lines
                continue;
            }
            String kind = line.split(",")[0].trim();
            if (kind.equals("MEDICINE") || kind.equals("OTC")) {
                Medicine medicine = Medicine.fromCsv(line);
                if (medicine != null) {
                    if (medicines.containsKey(medicine.getCode())) {
                        System.out.println("  skipped (duplicate medicine code): " + line);
                    } else {
                        medicines.put(medicine.getCode(), medicine);
                        medicinesLoaded = medicinesLoaded + 1;
                    }
                }
            } else {
                Prescription prescription = Prescription.fromCsv(line, medicines);
                if (prescription != null) {
                    records.add(prescription);
                    recordsLoaded = recordsLoaded + 1;
                }
            }
        }
        System.out.println("  loaded " + medicinesLoaded + " medicine(s) and "
                + recordsLoaded + " record(s) from " + file);
        return true;
    }
}
