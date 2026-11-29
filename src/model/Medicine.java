package model;
/**
* Name: Aikaterini Melitini Balanika
* ID: 277271
* */
public class Medicine {

    //identifies the medicine code
    private final String code;
    // name of medicine
    private String name;
    // whether it is tablet, capsule, syrup or cream
    private DosageType type;
    // price of one unit (in euros)
    private double unitPrice;
    // how many units are available
    private int stock;


    /**
     * Constructor for the medicine
     * Validation/checks are in the setters
     *
     *  @param code      the medicine code, it must not be empty
     *  @param name      the medicine name, it must not be empty
     *  @param type      the dosage type, it must not be null
     *  @param unitPrice price per unit, it must be greater than zero
     *  @param stock     units on the shelf, it must be zero or more
     *  @throws IllegalArgumentException if any value is invalid
     * */
    public Medicine(String code, String name, DosageType type, double unitPrice, int stock) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Medicine code cannot be empty.");
        }
        this.code = code.trim();
        setName(name);
        setType(type);
        setUnitPrice(unitPrice);
        setStock(stock);
    }

    //sets the name
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Medicine name cannot be empty.");
        }
        this.name = name.trim();
    }

    //sets the dosage form
    public void setType(DosageType type) {
        if (type == null) {
            throw new IllegalArgumentException("Please choose a dosage type.");
        }
        this.type = type;
    }

    //sets the price of one unit
    public void setUnitPrice(double unitPrice) {
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than zero.");
        }
        this.unitPrice = unitPrice;
    }

    //sets the stock level
    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        this.stock = stock;
    }

    //returns the medicine code
    public String getCode() {
        return code;
    }

    //returns the name
    public String getName() {
        return name;
    }

    //returns the dosage type
    public DosageType getType() {
        return type;
    }

    //returns the price for one unit
    public double getUnitPrice() {
        return unitPrice;
    }

    //returns the stock level
    public int getStock() {
        return stock;
    }

    //checks if medicine needs prescription
    public boolean requiresPrescription() {
        return true;
    }

    /**
     * Takes units off the shelf when a prescription is dispensed.
     * Returns false instead of going below zero.
     *
     * @param quantity the number of units dispensed
     * @return true if the stock was reduced, false if there was not enough
     */

    public boolean reduceStock(int quantity) {
        if (quantity <= stock) {
            stock = stock - quantity;
            return true;
        } else {
            return false;
        }
    }

    //describe the medicine in one line
    @Override
    public String toString() {
        return code + " " + name + " (" + type + ") " + String.format("%.2f", unitPrice) + " EUR, " + stock + " in stock";
    }
}
