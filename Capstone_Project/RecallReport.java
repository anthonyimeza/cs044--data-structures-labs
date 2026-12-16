import java.time.Instant;
import java.util.Set;

/*
*   Creates audit log of any possible contaminated products and shows
*   the ingredient (rawMaterial), impacted products + amount, and timestamp for when it was found
*/

public class RecallReport {

    private final String rawMaterialName;
    private final Set<String> impactedProducts;
    private final Instant timestamp;

    public RecallReport(String rawMaterialName, Set<String> impactedProducts) {
        //Separate checks, Checks name for null/blank
        if (rawMaterialName == null || rawMaterialName.isBlank()) {
            throw new IllegalArgumentException("Raw Material must not be null or blank.");
        }
        //Can be blank -> meaning no impacted products.
        if (impactedProducts == null) {
            throw new IllegalArgumentException("Impacted Products cannot be null.");
        }
        //Gets time of creation and creates copy of set it isn't changed.
        this.timestamp = Instant.now();
        this.rawMaterialName = rawMaterialName;
        this.impactedProducts = Set.copyOf(impactedProducts);

    }


    public String getRawMaterialName() {

        return rawMaterialName;
    }

    //Returns unmodifiable view of impacted product names
    public Set<String> getImpactedProducts() {

        return impactedProducts;
    }

    public Instant getTimestamp() {

        return timestamp;
    }
    //Gets # of impacted products
    public int getImpactedCount() {

        return impactedProducts.size();
    }

    @Override
    public String toString() {

        StringBuilder sb = new StringBuilder();

        sb.append("CHECKING INGREDIENT: ")
                .append(rawMaterialName)
                .append(" | NUMBER OF PRODUCTS IMPACTED FOUND: ")
                .append(getImpactedCount())
                .append(System.lineSeparator());
        sb.append("TIMESTAMP: ")
                .append(timestamp)
                .append(System.lineSeparator());
        sb.append("IMPACTED PRODUCTS:")
                .append(System.lineSeparator());

        if (impactedProducts.isEmpty()) {
            sb.append(" - (none)")
            .append(System.lineSeparator());
        }
        else {
            for (String product : impactedProducts) {
                sb.append(" - ")
                        .append(product)
                        .append(System.lineSeparator());

            }
        }

        return sb.toString();
    }
}
