/**
* Name: Aikaterini Melitini Balanika
* ID: 277271
* */
public class Medicine {

    private final String code;
    private String name;
    private DosageType type;
    private double unitPrice;
    private int stock;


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

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Medicine name cannot be empty.");
        }
        this.name = name.trim();
    }

    public void setType(DosageType type) {
        if (type == null) {
            throw new IllegalArgumentException("Please choose a dosage type.");
        }
        this.type = type;
    }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than zero.");
        }
        this.unitPrice = unitPrice;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        this.stock = stock;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public DosageType setType() {
        return type;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getStock() {
        return stock;
    }
}
