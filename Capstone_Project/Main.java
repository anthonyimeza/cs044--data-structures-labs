import java.util.Scanner;
import java.util.Set;

public class Main {

    public static void main(String[] args) {

        RecallService service = new RecallService();
        boolean passed = true;

        try (Scanner sc = new Scanner(System.in)) {


            //Step 1: Register finished products, sub-products, and raw materials.
            System.out.println("=== Step 1: Registering BOM Tree Nodes ===");
            service.registerNode("FP-100", "Caeser Salad Kit");
            service.registerNode("SP-10", "Caeser Dressing");
            service.registerNode("SP-20", "Salad Toppings Mix");
            service.registerNode("RM-01", "Lettuce");
            service.registerNode("RM-02", "Crouton");
            service.registerNode("RM-03", "Tomatoes");
            service.registerNode("RM-04", "Anchovy Paste");

            service.registerNode("FP-200", "Turkey Sandwich");
            service.registerNode("RM-05", "Turkey");
            service.registerNode("RM-06", "Bread");
            service.registerNode("RM-07", "Mayonnaise");
            service.registerNode("RM-08", "Pickles");
            System.out.println("REGISTERED: " + service.getRegisteredNodeCount() + " BOM Nodes.");

            if (service.getRegisteredNodeCount() == 12) {
                System.out.println("[PASS]: Registered the correct amount of nodes (12).");
            } else {
                System.out.println("[FAIL]: Expected 12 registered nodes.");
            }


            if (!demoContinue(sc)) {
                System.out.println(passed ? "PASS" : "FAIL");
                return;
            }


            //Step 2: Linking BOM Nodes & Hierarchy
            System.out.println("\n=== Step 2: Linking Ingredients & Sub-Products ===");
            //Caeser Salad
            service.linkIngredient("FP-100", "SP-10");
            service.linkIngredient("FP-100", "SP-20");
            service.linkIngredient("SP-10", "RM-04");
            service.linkIngredient("SP-20", "RM-01");   //RM-01: Lettuce (Shared)
            service.linkIngredient("SP-20", "RM-02");
            service.linkIngredient("SP-20", "RM-03");
            //Turkey Sandwich
            service.linkIngredient("FP-200", "RM-01");  //RM-01: Lettuce (Shared)
            service.linkIngredient("FP-200", "RM-05");
            service.linkIngredient("FP-200", "RM-06");
            service.linkIngredient("FP-200", "RM-07");

            System.out.println("BOM Tree Nodes are now Linked.");

            if (!demoContinue(sc)) {
                System.out.println(passed ? "PASS" : "FAIL");
                return;
            }

            //Step 3:
            System.out.println("\n=== Step 3: Raw Materials for FP-100 ===");
            Set<String> fp100Materials = service.getRawMaterials("FP-100");
            fp100Materials.forEach(item -> System.out.println(" + " + item));

            Set<String> expectedFp100 = Set.of(
                    "RM-04 - Anchovy Paste",
                    "RM-01 - Lettuce",
                    "RM-02 - Crouton",
                    "RM-03 - Tomatoes"
            );

            System.out.println("\n=== Raw Materials for FP-200 ===");
            Set<String> fp200Materials = service.getRawMaterials("FP-200");
            fp200Materials.forEach(item -> System.out.println(" + " + item));

            Set<String> expectedFp200 = Set.of(
                    "RM-01 - Lettuce",
                    "RM-05 - Turkey",
                    "RM-06 - Bread",
                    "RM-07 - Mayonnaise"
            );

            if (fp100Materials.equals(expectedFp100) && fp200Materials.equals(expectedFp200)) {
                System.out.println("[PASS]: Both products have the correct Raw Materials.");
            } else {
                System.out.println("[FAIL]: Unexpected raw materials for one of the FP's.");
                passed = false;
            }

            if (!demoContinue(sc)) {
                System.out.println(passed ? "PASS" : "FAIL");
                return;
            }

            //Step 4: Flag Recall
            System.out.println("\n=== Step 4: Flag Recall for RM-01 ===");
            Set<String> flagged = service.flagRecall("RM-01");
            System.out.println("Impacted Products: " + flagged);

            Set<String> expectedFlagged = Set.of(
                    "FP-100 - Caeser Salad Kit",
                    "FP-200 - Turkey Sandwich"
            );
            if (flagged.equals(expectedFlagged)) {
                System.out.println("[PASS]: Both FP-100 and FP-200 have been flagged for RM-01.");
                System.out.println();
            } else {
                System.out.println("[FAIL]: Expected both FP-100 and FP-200 to be flagged for RM-01.");
                passed = false;
            }

            if (!demoContinue(sc)) {
                System.out.println(passed ? "PASS" : "FAIL");
                return;
            }

            //Step 5: Generate Audit Report
            System.out.println("\n=== Step 5: Audit Recall Reports ===");
            RecallReport impactedReport = service.generateRecallReport("RM-01");
            System.out.println(impactedReport);

            if (impactedReport.getImpactedCount() == 2 && "Lettuce".equals(impactedReport.getRawMaterialName())) {
                System.out.println("[PASS] Shared-Ingredient: Node RM-01 has 2 impacted products.");
                System.out.println();
            } else {
                System.out.println("[FAIL] Shared-Ingredient: Expected two impacted products for RM-01.");
                passed = false;
            }

            //Safe Report to demonstrate
            RecallReport safeReport = service.generateRecallReport("RM-08");
            System.out.println(safeReport);

            if (safeReport.getImpactedCount() == 0 && safeReport.getImpactedProducts().isEmpty()) {
                System.out.println("[PASS] Edge-Case: Unlinked node RM-08 has 0 impacted products.");
                System.out.println();
            } else {
                System.out.println("[FAIL] Edge-Case: Expected zero impacted products for RM-08.");
                passed = false;
            }

            //Extra Step: Checking IllegalArgumentException
            System.out.println("Testing for non-existent node...");

            boolean threwExpected = false;
            try {
                service.flagRecall("NON-EXISTENT");
            } catch (IllegalArgumentException ex) {
                threwExpected = true;
            }

            if (threwExpected) {
                System.out.println("[PASS] Edge-Case: Unknown key rejected with IllegalArgumentException.");
            } else {
                System.out.println("[FAIL] Edge-Case: expected IllegalArgumentException for unknown key.");
                passed = false;
            }





            System.out.println(passed ? "\n DEMONSTRATION PASSED" : "\nDEMONSTRATION FAILED");
        }
    }

        //For demonstration
        private static boolean demoContinue (Scanner sc){
            while (true) {
                System.out.print("Continue (Y/N)?: ");
                String choice = sc.nextLine().trim().toUpperCase();

                if (choice.equals("Y")) {
                    return true;
                }

                if (choice.equals("N")) {
                    System.out.println("Exiting...");
                    return false;
                }
                System.out.println("Please enter Y or N.");
            }
        }

    }

