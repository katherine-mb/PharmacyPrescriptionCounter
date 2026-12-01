package model;
/**
 * A prescription for a long-term medicine is dispensed several times
 * A repeat prescription IS A prescription.
 *
 * Name: Aikaterini Balanika
 * ID: 277271
 * Personalization Row Number: 1
 */
public class RepeatPrescription extends Prescription{

    //how many times in total the doctor allows it to be dispensed
    private final int totalRefills;

    // how many of the refills have been used
    private int refillsUsed;

    /**
     * A constructor for a repeat prescription
     *
     * @param patientName  the patient's name
     * @param medicine     the medicine
     * @param quantity     units per refill
     * @param doctorName   the doctor's name
     * @param totalRefills refills allowed but at least 2 (otherwise it is a one-off)
     * @throws IllegalArgumentException if any value is invalid
     */
    public RepeatPrescription(String patientName, Medicine medicine, int quantity, String doctorName, int totalRefills) {
        super(patientName, medicine, quantity, doctorName);
        if (totalRefills < 2) {
            throw new IllegalArgumentException("A repeat prescription needs at least 2 refills.");
        }
        this.totalRefills = totalRefills;
        refillsUsed = 0;
    }

    /**
     * A repeat may be dispensed while refills are left
     * Same method as in OneOffPrescription
     *
     * @return true if at least one refill is left
     */
    @Override
    public boolean canBeDispensed() {
        if (refillsUsed < totalRefills) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Uses one refill, if any are left.
     *
     * @return true if a refill was used, false if none were left
     */
    @Override
    public boolean dispense() {
        if (canBeDispensed()) {
            refillsUsed = refillsUsed + 1;
            return true;
        } else {
            return false;
        }
    }

    //returns the number of refills allowed
    public int getTotalRefills() {
        return totalRefills;
    }

    //returns the number of refills used
    public int getRefillsUsed() {
        return refillsUsed;
    }

    /**
     * Sets the refills used
     *
     * @param refillsUsed between 0 and the total refills
     * @throws IllegalArgumentException if outside that range
     */
    public void setRefillsUsed(int refillsUsed) {
        if (refillsUsed < 0 || refillsUsed > totalRefills) {
            throw new IllegalArgumentException("Refills used must be between 0 and " + totalRefills + ".");
        }
        this.refillsUsed = refillsUsed;
    }

    @Override
    public String toCsv() {
        return String.join(",", "REPEAT", getPatientName(), getMedicine().getCode(), String.valueOf(getQuantity()), getDoctorName(), String.valueOf(totalRefills), String.valueOf(refillsUsed));
    }

    //adds the kind and refills left to the description
    @Override
    public String toString() {
        int refillsLeft = totalRefills - refillsUsed;
        return "Repeat | " + super.toString() + " | refills left: " + refillsLeft + " of " + totalRefills;
    }
}
