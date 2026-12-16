import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;


import java.util.Set;


import static org.junit.jupiter.api.Assertions.*;

class RecallServiceTest {

    private RecallService service;

    @BeforeEach
    void setup() {
        service = new RecallService();
    }

    @Test
    void normalFlow_Operations() {
        service.registerNode("FP-1", "Garden Salad");
        service.registerNode("SP-1","Prepped Greens");
        service.registerNode("RM-1","Carrots");
        service.registerNode("RM-2","Lettuce");
        service.registerNode("RM-3","Cucumbers");

        service.linkIngredient("FP-1","SP-1");
        service.linkIngredient("SP-1","RM-1");
        service.linkIngredient("SP-1","RM-2");
        service.linkIngredient("SP-1","RM-3");

        Set<String> materials = service.getRawMaterials("FP-1");
        assertEquals(Set.of("RM-1 - Carrots", "RM-2 - Lettuce", "RM-3 - Cucumbers"), materials);
        assertThrows(UnsupportedOperationException.class, () -> materials.add("RM-3 - Kale"));

        RecallReport report = service.generateRecallReport("RM-1");
        assertEquals("Carrots", report.getRawMaterialName());
        assertEquals(1, report.getImpactedCount());
        assertTrue(report.getImpactedProducts().contains("FP-1 - Garden Salad"));
        assertNotNull(report.getTimestamp());

    }

    @Test
    void sharedIngredient_flagsBothProducts_exclusiveIngredient_flagsOnlyOwner() {
        service.registerNode("FP-100", "Caeser Salad Kit");
        service.registerNode("SP-10", "Caeser Dressing");
        service.registerNode("SP-20", "Salad Toppings Mix");
        service.registerNode("RM-01", "Lettuce");
        service.registerNode("RM-02", "Anchovy Paste");

        service.registerNode("FP-200", "Turkey Sandwich");
        service.registerNode("RM-04", "Turkey");
        service.registerNode("RM-05", "Bread");
        service.registerNode("RM-06", "Mayonnaise");

        service.linkIngredient("FP-100", "SP-10");
        service.linkIngredient("FP-100", "SP-20");
        service.linkIngredient("SP-10", "RM-01");
        service.linkIngredient("SP-20", "RM-02");

        service.linkIngredient("FP-200", "RM-01");
        service.linkIngredient("FP-200", "RM-04");
        service.linkIngredient("FP-200", "RM-05");
        service.linkIngredient("FP-200", "RM-06");

        //Shared
        Set<String> sharedFlagged = service.flagRecall("RM-01");

        assertEquals(
                Set.of("FP-100 - Caeser Salad Kit", "FP-200 - Turkey Sandwich"),
                sharedFlagged
        );

        RecallReport sharedReport = service.generateRecallReport("RM-01");
        assertEquals("Lettuce", sharedReport.getRawMaterialName());
        assertEquals(2, sharedReport.getImpactedCount());
        assertEquals(
                Set.of("FP-100 - Caeser Salad Kit", "FP-200 - Turkey Sandwich"),
                sharedReport.getImpactedProducts()
        );

        //Non-Shared
        Set<String> unsharedFlagged = service.flagRecall("RM-04");
        assertEquals(Set.of("FP-200 - Turkey Sandwich"), unsharedFlagged);


        RecallReport unsharedReport = service.generateRecallReport("RM-04");
        assertEquals("Turkey", unsharedReport.getRawMaterialName());
        assertEquals(1, unsharedReport.getImpactedCount());
        assertEquals(Set.of("FP-200 - Turkey Sandwich"), unsharedReport.getImpactedProducts());
        assertFalse(unsharedReport.getImpactedProducts().contains("FP-100 - Caeser Salad Kit"));


        //Other Non-Shared Ingredient
        RecallReport anchovyReport = service.generateRecallReport("RM-02");
        assertEquals("Anchovy Paste", anchovyReport.getRawMaterialName());
        assertEquals(1, anchovyReport.getImpactedCount());
        assertEquals(Set.of("FP-100 - Caeser Salad Kit"), anchovyReport.getImpactedProducts());

    }


    @Test
    void edgeCase_zeroImpactedProductsProducesEmptyReport() {
        service.registerNode("FP-1", "Garden Salad");
        service.registerNode("RM-1", "Lettuce");
        service.registerNode("RM-99", "Unused Veggie");
        service.linkIngredient("FP-1", "RM-1");

        Set<String> flagged = service.flagRecall("RM-99");
        assertTrue(flagged.isEmpty());

        RecallReport report = service.generateRecallReport("RM-99");
        assertEquals(0, report.getImpactedCount());
        assertTrue(report.getImpactedProducts().isEmpty());

    }

    @Test
    void edgeCase_unlinkedRootNodeActsItsOwnLeafAndRoot() {
        service.registerNode("FP-SOLO","Single Ingredient");

        assertEquals(Set.of("FP-SOLO - Single Ingredient"), service.getRawMaterials("FP-SOLO"));
        assertTrue(service.flagRecall("FP-SOLO").isEmpty());

    }

    @Test
    void edgeCase_invalidKeys_DupeIds_And_SelfLinksThrow() {
        assertThrows(IllegalArgumentException.class, () -> service.registerNode(null, "Item"));
        assertThrows(IllegalArgumentException.class, () -> service.registerNode(" ", "Item"));
        assertThrows(IllegalArgumentException.class, () -> service.registerNode("ID-1", " "));

        service.registerNode("ID-1", "First");
        assertThrows(IllegalArgumentException.class, () -> service.registerNode("ID-1", "Duplicate"));
        assertThrows(IllegalArgumentException.class, () -> service.linkIngredient("ID-1", "ID-1"));
        assertThrows(IllegalArgumentException.class, () -> service.linkIngredient("ID-1", "MISSING"));
        assertThrows(IllegalArgumentException.class, () -> service.getRawMaterials("MISSING"));
        assertThrows(IllegalArgumentException.class, () -> service.flagRecall("MISSING"));
        assertThrows(IllegalArgumentException.class, () -> service.generateRecallReport(""));

    }

}
