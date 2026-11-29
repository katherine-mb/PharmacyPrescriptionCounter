package model;
/**
 * A prescription can either be one-off or repeat
 * Abstract: a prescription is always either one-off or repeat, and only the kind
 * knows whether it can still be dispensed.
 */
public abstract class Prescription {

    // the dispensing service free of 8% of the medicine cost
    public static final double DISPENSING_FEE = 0.08;

    // patient's full name
    private String patientName;
    // the prescribed medicine
    private Medicine medicine;
    // units needed by the patient
    private int quantity;
    // name of the doctor who prescribed the medicine
    private String doctorName;

    /**
     * Constructor for a prescription. The checks are in the setters.
     *
     * @param patientName the patient's name; must not be empty
     * @param medicine    the medicine; must not be null
     * @param quantity    units per dispensing; at least 1
     * @param doctorName  the doctor's name; must not be empty
     * @throws IllegalArgumentException if any value is invalid
     */
    public Prescription(String patientName, Medicine medicine, int quantity, String doctorName) {
        setPatientName(patientName);
        setMedicine(medicine);
        setQuantity(quantity);
        setDoctorName(doctorName);
    }

    //sets the patient's name
    public void setPatientName(String patientName){
        if (patientName == null || patientName.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name cannot be empty.");
        }
        this.patientName = patientName.trim();
    }

    //sets the medicine
    public void setMedicine(Medicine medicine){
        if (medicine == null) {
            throw new IllegalArgumentException("Please choose a medicine.");
        }
        this.medicine = medicine;
    }

    //sets the quantity
    public void setQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        this.quantity = quantity;
    }

    //sets the doctor name
    public void setDoctorName(String doctorName) {
        if (doctorName == null || doctorName.trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor name cannot be empty");
        }
        this.doctorName = doctorName.trim();
    }


    //returns the patient's name
    public String getPatientName() {
        return patientName;
    }

    //returns the medicine
    public Medicine getMedicine() {
        return medicine;
    }

    //returns the quantity
    public int getQuantity() {
        return quantity;
    }

    //returns the doctor name
    public String getDoctorName() {
        return doctorName;
    }

    /**
     * The calculation of what the patient pays at hte counter,
     * which is medication they are checking out and the 8% fee
     *
     * @return the total in EURO
     */
    public double calculateTotal() {
        double baseCost = medicine.getUnitPrice() * quantity;
        double fee = baseCost * DISPENSING_FEE;
        return baseCost + fee;
    }

    //whether the prescription may be dispensed now
    //each kind has its own rule
    public abstract boolean canBeDispensed();

    //records one despensing (if allowed)
    public abstract boolean dispense();

    @Override
    public String toString() {
        return patientName + " | " + medicine.getName() + " x " + quantity + " | " + doctorName + " | " + String.format("%.2f", calculateTotal()) + " EUR";
    }
}
