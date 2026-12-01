package store;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import model.DosageType;
import model.Medicine;
import model.Prescription;

/**
 * Answers questions about the pharmacy's records and medicines: the statistic,
 * searching, filtering and sorting. Every method is a single stream pipeline.
 *
 * Name: Aikaterini Balanika
 * ID: 277271
 * Personalization Row Number: 1
 */

public class PharmacyReport {

    private final List<Prescription> records;

    private final List<Medicine> medicines;

    /**
     * Constructor for a report over the given records and medicines.
     *
     * @param records   the dispensed prescriptions, e.g. pharmacy.getRecords()
     * @param medicines the medicines, e.g. pharmacy.getMedicines()
     */
    public PharmacyReport(List<Prescription> records, List<Medicine> medicines) {
        this.records = records;
        this.medicines = medicines;
    }

    /** The average amount a patient pays for a prescription,
     * including the 8% dispensing fee.
     *
     * average() gives an OptionalDouble, because there is no average of nothing:
     * orElse(0.0) says what to show when no prescription has been dispensed yet.
     *
     * @return the mean total in euro, or 0.0 if there are no records
     */
    public double averageTotal() {
        return records.stream()
                .mapToDouble(Prescription::calculateTotal)
                .average()
                .orElse(0.0);
    }

    /**
     * The same average, worked out separately for each dosage type.
     * groupingBy sorts the records into one box per type, and averagingDouble
     * averages each box
     * Wrapped in a TreeMap so the types come out in a fixed order.
     *
     * @return each dosage type that has records, with its average total in euro
     */
    public Map<DosageType, Double> averageTotalByType() {
        return new TreeMap<>(records.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getMedicine().getType(),
                        Collectors.averagingDouble(Prescription::calculateTotal))));
    }

    /**
     * Finds the records whose patient name contains the given text, ignoring
     * upper and lower case. An empty search shows every record.
     *
     * @param text part of a patient's name
     * @return the matching records, in the order served
     */
    public List<Prescription> searchByPatient(String text) {
        if (text == null || text.trim().isEmpty()) {
            return records.stream().toList();
        }
        String wanted = text.trim().toLowerCase();
        return records.stream()
                .filter(p -> p.getPatientName().toLowerCase().contains(wanted))
                .toList();
    }

    /**
     * Keeps only the records for medicines of one dosage type.
     *
     * @param type the dosage type to keep
     * @return the matching records, in the order served
     */
    public List<Prescription> filterByType(DosageType type) {
        return records.stream()
                .filter(p -> p.getMedicine().getType() == type)
                .toList();
    }

    /**
     * Medicines running low, the emptiest first, so the pharmacist knows what to order.
     *
     * @param threshold a medicine is "low" when its stock is below this
     * @return the low medicines, lowest stock first
     */
    public List<Medicine> lowStock(int threshold) {
        return medicines.stream()
                .filter(m -> m.getStock() < threshold)
                .sorted(Comparator.comparingInt(Medicine::getStock))
                .toList();
    }

    /**
     * The records, most expensive first.
     * reversed() turns "cheapest first" into "most expensive first".
     *
     * @return a new list, highest total first
     */
    public List<Prescription> sortedByTotal() {
        return records.stream()
                .sorted(Comparator.comparingDouble(Prescription::calculateTotal).reversed())
                .toList();
    }

    /**
     * The records in alphabetical order of patient, where two records belong to
     * the same patient, by medicine name.
     *
     * @return a new list, A to Z by patient
     */
    public List<Prescription> sortedByPatient() {
        return records.stream()
                .sorted(Comparator.comparing(Prescription::getPatientName)
                        .thenComparing(p -> p.getMedicine().getName()))
                .toList();
    }
}
