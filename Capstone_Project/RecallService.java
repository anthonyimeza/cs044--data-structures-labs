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
        //Checks for null + blank
        requireNonBlank(id, "Node ID");
        requireNonBlank(name, "Name");

        //Checks for duplicate IDs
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
        //Checks for null & whitespace
        requireNonBlank(parentKey, "Parent Key");
        requireNonBlank(childKey, "Child Key");

        //Check for invalid link
        if (parentKey.equals(childKey)) {
            throw new IllegalArgumentException("Cannot link node as its own child.");
        }

        TreeNode parent = requireNode(parentKey, "Parent node key");
        TreeNode child = requireNode(childKey, "Child node key");

        //Child added to parent tree, then removed from finished products
        parent.addChild(child);
        finishedProductsIds.remove(childKey);
    }

    public int getRegisteredNodeCount() {
        return nodeIndex.size();
    }

    public Set<String> getRawMaterials (String productKey) {

        requireNonBlank(productKey, "Product key");
        TreeNode product = requireNode(productKey, "Product key");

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

        requireNonBlank(rawMaterialKey, "Raw material key");
        requireNode(rawMaterialKey, "Raw material key");

        Set<String> impactedProducts = new LinkedHashSet<>();

        for (String productId : finishedProductsIds) {
            TreeNode productNode = nodeIndex.get(productId);

            //Skips childless/unlinked nodes so they aren't considered as products
            if (productNode != null && !productNode.getChildren().isEmpty() && containsNodeId(productNode, rawMaterialKey)) {
                impactedProducts.add(productNode.getId() + " - " + productNode.getName());
            }
        }
        return Set.copyOf(impactedProducts);
    }

    //DFS Search (Checks for null then checks if node is match) recursively searches until target is found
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

        //Collect the impacted finished products
        Set<String> impactedProducts = flagRecall(rawMaterialKey);
        //Find suspect node so name can be read in report
        TreeNode suspect = nodeIndex.get(rawMaterialKey);
        //Build the audit report with suspects, names, matches and timestamps
        return new RecallReport(suspect.getName(), impactedProducts);

    }

    //Helper for checks instead of methods having their own check logic
    private void requireNonBlank (String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be null or blank");
        }
    }
    //Helper for null node checks
    private TreeNode requireNode(String key, String label) {
        TreeNode node = nodeIndex.get(key);

        if (node == null) {
            throw new IllegalArgumentException("Unknown " + label + ": " + key);
        }
        return node;
    }

}
