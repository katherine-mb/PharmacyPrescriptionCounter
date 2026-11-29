package store;

import model.Medicine;
import model.OverTheCounterMedicine;
import model.Prescription;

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
        // A repeat prescription comes back several times: record it only once.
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
}
