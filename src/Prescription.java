/**
 * A prescription can either be one-off or repeat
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

    public Prescription(String patientName, Medicine medicine, int quantity, String doctorName) {
        setPatientName(patientName);
        setMedicine(medicine);
        setQuantity(quantity);
        setDoctorName(doctorName);
    }

    public void setPatientName(String patientName){
        if (patientName == null || patientName.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name cannot be empty.");
        }
        this.patientName = patientName.trim();
    }

    public void setMedicine(Medicine medicine){
        if (medicine == null) {
            throw new IllegalArgumentException("Please choose a medicine.");
        }
        this.medicine = medicine;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        this.quantity = quantity;
    }

    public void setDoctorName(String doctorName) {
        if (doctorName == null || doctorName.trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor name cannot be empty");
        }
        this.doctorName = doctorName.trim();
    }


    public String getPatientName() {
        return patientName;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public double calculateTotal() {
        double baseCost = medicine.getUnitPrice() * quantity;
        double fee = baseCost * DISPENSING_FEE;
        return baseCost + fee;
    }

    public abstract boolean canBeDispensed();

    public abstract boolean dispense();

    @Override
    public String toString() {
        return patientName + " | " + medicine.getName() + " x " + quantity + " | " + doctorName + " | " + String.format("%.2f", calculateTotal()) + " EUR";
    }
}
