# System Design: Supply Chain Traceability & Product Recall

## UML Class Design

![CapstoneProject.png](CapstoneProject.png)

## Data Structure Selection

* List<TreeNode> (ArrayList) - Used for fast iteration in traversal and preserves recipe order/assembly order.


* Map<String, TreeNode> (HashMap) Recall service - Used for its fast retrieval, insertion, and removal speed.


* Set<String> (LinkedHashSet, HashSet) - Preserves uniqueness of store products/raw materials so there isn't duplicated entries or double counting, keeps top level candidates (full products).

## Big-O Expectations

* Node Registration (registerNode) - O(1) average, O(n) worst-case. Resizing across n entries would be
O(n) in the worst case.


* Link Ingredient (linkIngredient) - O(1) average, O(n) worst-case. 


* Raw Material (getRawMaterials) - Best-Case O(n), O(n) worst-case. You would have to visit most nodes in the hierarchy.


* Recall Tracing (flagRecall) - Best-Case O(n), Worst-Case O(n). Scanning/Traversing the hierarchy to find products containing the raw material
would visit nodes/subtrees across the tree hierarchy to find impacted finished products.


* generateRecallReport(rawMaterialId) - Best-Case O(n), Worst-Case O(n). Runs the recall lookup and then builds the snapshot.


* getRegisteredNode() - O(1). Worst-Case O(1). Returns the tracked size directly.
