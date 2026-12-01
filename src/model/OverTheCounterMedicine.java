package model;
/**
 * A medicine sold without a prescription
 * An over-the-counter medicine IS A medicine, so it inherits the code, name,
 * form, price and stock.
 *
 * Name: Aikaterini Melitini Balanika
 * ID: 277271
 * Personalization Row Number: 1
 */
public class OverTheCounterMedicine extends Medicine {

    // the most units one customer may buy in one sale
    private int maxPerSale;

    /**
     * Constructor for an over-the-counter medicine.
     *
     * @param code       the medicine code; must not be empty
     * @param name       the name; must not be empty
     * @param type       the dosage form; must not be null
     * @param unitPrice  price per unit; greater than zero
     * @param stock      units on the shelf; zero or more
     * @param maxPerSale the most units per sale; at least 1
     * @throws IllegalArgumentException if any value is invalid
     */
    public OverTheCounterMedicine(String code, String name, DosageType type, double unitPrice, int stock, int maxPerSale) {
        super(code, name, type, unitPrice, stock);
        setMaxPerSale(maxPerSale);
    }

    //returns the maximum units per customer per sale
    public int getMaxPerSale() {
        return maxPerSale;
    }

    //sets tthe maximum limit per sale
    public void setMaxPerSale(int maxPerSale) {
        if (maxPerSale < 1) {
            throw new IllegalArgumentException("The limit per sale must be at least 1");
        }
        this.maxPerSale = maxPerSale;
    }

    //no prescription is needed (same method as in medicine)
    @Override
    public boolean requiresPrescription() {
        return false;
    }

    /**
     * What the customer pays
     * Price times quantity plus the same 8% service charge as a prescription
     * The rate is declared once, in Prescription, and reused here.
     *
     * @param quantity the number of units sold
     * @return the total in euro
     */
    public double calculateSalePrice(int quantity) {
        double baseCost = getUnitPrice() * quantity;
        double fee = baseCost * Prescription.DISPENSING_FEE;
        return baseCost + fee;
    }

    /**
     * Sells units over the counter, within the limit per sale.
     *
     * @param quantity the number of units wanted; between 1 and the limit
     * @return true if sold, false if there was not enough stock
     * @throws IllegalArgumentException if the quantity is outside 1 to the limit
     */
    public boolean sell(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        if (quantity > maxPerSale) {
            throw new IllegalArgumentException("At most  " + maxPerSale + " of " + getName() + " can be sold to one customer.");
        }
        return reduceStock(quantity);
    }

    /**
     * The over-the-counter medicine as one CSV line.
     * Overrides Medicine.toCsv().
     */
    @Override
    public String toCsv() {
        return String.join(",", "OTC", getCode(), getName(), getType().name(), String.valueOf(getUnitPrice()), String.valueOf(getStock()), String.valueOf(maxPerSale));
    }


    //adds the limit to the parent's description
    @Override
    public String toString() {
        return super.toString() + " | over the counter, max " + maxPerSale + " per sale";
    }
}
