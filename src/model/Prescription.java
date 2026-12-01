package model;

import java.util.Map;

/**
 * A prescription can either be one-off or repeat
 * Abstract: a prescription is always either one-off or repeat, and only the kind
 * knows whether it can still be dispensed.
 *
 * Name: Aikaterini Melitini Balanika
 * ID: 277271
 * Personalization Row Number: 1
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
        if (patientName.contains(",")) {
            throw new IllegalArgumentException("Patient name cannot contain a comma.");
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
        if (doctorName.contains(",")) {
            throw new IllegalArgumentException("Doctor name cannot contain a comma.");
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

    /**
     * The prescription as one line of the CSV file. Each kind writes its own
     * fields, so this has no body here
     *
     * @return one line of CSV
     */
    public abstract String toCsv();

    public static Prescription fromCsv(String line, Map<String, Medicine> medicines) {
        String[] parts = line.split(",");
        String kind = parts[0].trim();

        if (kind.equals("ONEOFF")) {
            if (parts.length != 6) {
                System.out.println(" skipped (a one-off prescription needs 6 fields): " + line);
                return null;
            }
        } else if (kind.equals("REPEAT")) {
            if (parts.length != 7) {
                System.out.println(" skipped (a repeat prescription needs 7 fields): " + line);
                return null;
            }
        } else {
            System.out.println(" skipped (unknown kind of prescription): " + line);
            return null;
        }

        // a medicine must exist
        Medicine medicine = medicines.get(parts[2].trim());
        if (medicine == null) {
            System.out.println("  skipped (no medicine with code " + parts[2].trim() + "): " + line);
            return null;
        }

        try {
            String patientName = parts[1].trim();
            int quantity = Integer.parseInt(parts[3].trim());
            String doctorName = parts[4].trim();
            if (kind.equals("ONEOFF")) {
                OneOffPrescription oneOff = new OneOffPrescription(patientName, medicine, quantity, doctorName);
                oneOff.setDispensed(Boolean.parseBoolean(parts[5].trim()));
                return oneOff;
            } else {
                int totalRefills = Integer.parseInt(parts[5].trim());
                RepeatPrescription repeat = new RepeatPrescription(patientName, medicine, quantity, doctorName, totalRefills);
                repeat.setRefillsUsed(Integer.parseInt(parts[6].trim()));
                return repeat;
            }
        } catch (NumberFormatException e) {
            // conversion failed
            System.out.println("  skipped (a number could not be read): " + line);
            return null;
        } catch (IllegalArgumentException e) {
            // a setter or constructor refused a value
            System.out.println("  skipped (" + e.getMessage() + "): " + line);
            return null;
        }
    }

    @Override
    public String toString() {
        return patientName + " | " + medicine.getName() + " x " + quantity + " | " + doctorName + " | " + String.format("%.2f", calculateTotal()) + " EUR";
    }
}
