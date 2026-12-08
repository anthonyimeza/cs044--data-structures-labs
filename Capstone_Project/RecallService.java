import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/* RecallService handles the linking and flagging logic of the products
 *
 * Utilizes nodeIndex for a fast look-up service for the TreeNodes
 * finishedProductIds for Tracking Top products
 */

class RecallService {


    private final Map<String, TreeNode> nodeIndex;
    //Tracks top products, nodes linked as children removed from this
    private final Set<String> finishedProductsIds;

    public RecallService() {
        this.nodeIndex = new HashMap<>();
        this.finishedProductsIds = new LinkedHashSet<>();
    }


    public TreeNode registerNode(String id, String name){
        //Checks for duplicate IDs
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Node ID must not be null or blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be null or blank.");
        }
        if (nodeIndex.containsKey(id)) {
            throw new IllegalArgumentException("Node with ID already registered: " + id);
        }

        //New nodes have no parent, treat as the top-level product
        TreeNode node = new TreeNode(id, name);
        nodeIndex.put(id, node);
        finishedProductsIds.add(id);
        return node;
    }

    public void linkIngredient (String parentKey, String childKey) {
        //Checks for null, whitespace, or invalid link
        if (parentKey == null || parentKey.isBlank()) {
            throw new IllegalArgumentException("Parent Key must not be null or blank");
        }
        if (childKey == null || childKey.isBlank()) {
            throw new IllegalArgumentException("Child Key must not be null or blank");
        }
        if (parentKey.equals(childKey)) {
            throw new IllegalArgumentException("Cannot link node as its own child.");
        }

        TreeNode parent = nodeIndex.get(parentKey);

        if (parent == null) {
            throw new IllegalArgumentException("Unknown Parent node key: " + parentKey);
        }

        TreeNode child = nodeIndex.get(childKey);

        if (child == null) {
            throw new IllegalArgumentException("Unknown child node key: " + childKey);
        }

        //Child added to parent tree, then removed from finished products
        parent.addChild(child);
        finishedProductsIds.remove(childKey);
    }

    public int getRegisteredNodeCount() {
        return nodeIndex.size();
    }

    public Set<String> getRawMaterials (String productKey) {
        if (productKey == null || productKey.isBlank()) {
            throw new IllegalArgumentException("Product key cannot be null or blank.");
        }

        TreeNode product = nodeIndex.get(productKey);

        if (product == null) {
            throw new IllegalArgumentException("Unknown product key: " + productKey);
        }

        Set<String> rawMaterials = new LinkedHashSet<>();
        collectRawMaterials(product, rawMaterials);

        //Returns snapshot copy so original set cannot be changed
        return Set.copyOf(rawMaterials);
    }

    //DFS Search (Checks for null or no children), then recursively searches
    private void collectRawMaterials(TreeNode node, Set<String> rawMaterials) {
        if (node == null) {
            return;
        }

        //Leaf nodes are considered as the raw materials
        if (node.getChildren().isEmpty()) {
            rawMaterials.add(node.getId() + " - " + node.getName());
            return;
        }
        //Recursive search
        for (TreeNode child : node.getChildren()) {
            collectRawMaterials(child, rawMaterials);
        }
    }

    public Set<String> flagRecall (String rawMaterialKey) {
        if (rawMaterialKey == null || rawMaterialKey.isBlank()) {
            throw new IllegalArgumentException("Raw Material key cannot be null or blank.");
        }
        //Suspect -> Possible compromised material
        TreeNode suspect = nodeIndex.get(rawMaterialKey);
        if (suspect == null) {
            throw new IllegalArgumentException("Unknown raw material key: " + rawMaterialKey);
        }

        Set<String> impactedProducts = new LinkedHashSet<>();

        for (String productId : finishedProductsIds) {
            TreeNode productNode = nodeIndex.get(productId);
            if (productNode != null && !productNode.getChildren().isEmpty() &&containsNodeId(productNode, rawMaterialKey)) {
                impactedProducts.add(productNode.getId() + " - " + productNode.getName());
            }
        }
        return Set.copyOf(impactedProducts);
    }

    //DFS Search (Checks for null then checks if node is match) recursively searches until traget is found
    private boolean containsNodeId (TreeNode current, String targetId) {
        if (current == null) {
            return false;
        }

        if (targetId.equals(current.getId())) {
            return true;
        }

        for (TreeNode child : current.getChildren()) {
            if (containsNodeId(child, targetId)) {
                return true;
            }
        }
        return false;
    }

    public RecallReport generateRecallReport(String rawMaterialKey) {
        //Check for null or blank
        if (rawMaterialKey == null || rawMaterialKey.isBlank()) {
            throw new IllegalArgumentException("Raw material key cannot be null or blank.");
        }
        //Find suspect node so name can be read in report
        TreeNode suspect = nodeIndex.get(rawMaterialKey);

        if (suspect == null) {
            throw new IllegalArgumentException("Unknown raw material key: " + rawMaterialKey);
        }
        //Collect the impacted finished products
        Set<String> impactedProducts = flagRecall(rawMaterialKey);

        //Build the audit report with suspects, names, matches and timestamps
        return new RecallReport(suspect.getName(), impactedProducts);
    }

}
