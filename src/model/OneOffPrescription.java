package model;
/**
 * A prescription dispensed once only, e.g. a course of antibiotics.
 * A one-off prescription IS A prescription.
 * Name: Aikaterini Balanika
 * ID: 277271
 * Personalization Row Number: 1
 */
public class OneOffPrescription extends Prescription {

    // True once the medicine has been handed over.
    private boolean dispensed;

    /**
     * Constructor for a one-off prescription that has not been dispensed yet.
     *
     * @param patientName the patient's name
     * @param medicine    the medicine
     * @param quantity    units to dispense
     * @param doctorName  the doctor's name
     * @throws IllegalArgumentException if any value is invalid
     */
    public OneOffPrescription (String patientName, Medicine medicine, int quantity, String doctorName) {
        super(patientName, medicine, quantity, doctorName);
        dispensed = false;
    }

    /**
     * A one-off may be dispensed only if it has not been already.
     *
     * @return true if not yet dispensed
     */
    @Override
    public boolean canBeDispensed() {
        if (dispensed) {
            return false;
        } else {
            return true;
        }
    }

    /**
     * Marks it as dispensed, if it was not already.
     *
     * @return true if recorded, false if it had already been dispensed
     */
    @Override
    public boolean dispense() {
        if (canBeDispensed()) {
            dispensed = true;
            return true;
        } else {
            return false;
        }
    }

    // returns whether it has been dispensed
    public boolean isDispensed() {
        return dispensed;
    }

    // sets whether it has been dispensed
    public void setDispensed(boolean dispensed) {
        this.dispensed = dispensed;
    }

     /**
     * The one-off prescription as one CSV line. The medicine is stored by its code.
     */
    @Override
    public String toCsv() {
        return String.join(",", "ONEOFF", getPatientName(), getMedicine().getCode(),
                String.valueOf(getQuantity()), getDoctorName(), String.valueOf(dispensed));
    }

    // adds the kind and status to the parent's description
    @Override
    public String toString() {
        String status;
        if (dispensed) {
            status = "dispensed";
        } else {
            status = "not dispensed";
        }
        return "One-off | " + super.toString() + " | " + status;
    }
}
