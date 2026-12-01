package model;
/**
* Name: Aikaterini Melitini Balanika
* ID: 277271
* Personalization Row Number: 1
*/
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
        if (code.contains(",")) {
            throw new IllegalArgumentException("Medicine code cannot contain a comma");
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
        if (name.contains(",")) {
            throw new IllegalArgumentException("Medicine name cannot contain a comma");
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

    /**
     * The medicine as one line of the CSV file. toCsv() only builds the line;
     * Pharmacy writes it.
     */
    public String toCsv() {
        return String.join(",", "MEDICINE", code, name, type.name(), String.valueOf(unitPrice),String.valueOf(stock));
    }

    /**
     * Rebuilds a medicine from one line of the CSV file.
     */
    public static Medicine fromCsv(String line) {
        String[] parts = line.split(",");
        String kind = parts[0].trim();

        if (kind.equals("MEDICINE")) {
            if (parts.length !=6) {
                System.out.println(" skipped (a medicine needs 6 fields): " + line);
                return null;
            }
        } else if (kind.equals("OTC")) {
            if (parts.length != 7) {
                System.out.println(" skipped (an over-the-counter medicine needs 7 fields): " + line);
                return null;
            }
        }else {
            System.out.println(" skipped (unknown kind of medicine): " + line);
            return null;
        }

        DosageType type;
        try {
            type = DosageType.valueOf(parts[3].trim());
        } catch (IllegalArgumentException e) {
            System.out.println(" skipped (unknown dosage type " + parts[3].trim() + "): " + line);
            return null;
        }

        try {
            String code = parts[1].trim();
            String name = parts[2].trim();
            double unitPrice = Double.parseDouble(parts[4].trim());
            int stock = Integer.parseInt(parts[5].trim());
            if (kind.equals("OTC")) {
                int maxPerSale = Integer.parseInt(parts[6].trim());
                return new OverTheCounterMedicine(code, name, type, unitPrice, stock, maxPerSale);
            } else {
                return new Medicine(code, name, type, unitPrice, stock);
            }
        // conversion failed, a word where a number belongs
        } catch (NumberFormatException e) {
                System.out.println(" skipped (a number could not be read): " + line);
                return null;
        // a setter refused a value like a negative price
        } catch (IllegalArgumentException e) {
            System.out.println(" skipped (" + e.getMessage() + "): " + line);
            return null;
        }
    }

    //describe the medicine in one line
    @Override
    public String toString() {
        return code + " " + name + " (" + type + ") " + String.format("%.2f", unitPrice) + " EUR, " + stock + " in stock";
    }
}
