
import java.util.*;

class TreeNode {
    private final String id;
    private final String name;
    private final List<TreeNode> children = new ArrayList<>();

    public TreeNode (String id, String name){
        //Separate authenticity checks for specific errors
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID must not be null or blank.");
        }
        //Both checks for null or whitespace
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("NAME must not be null or blank.");
        }

        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
    //Mainly for reading the list
    public List<TreeNode> getChildren() {
        return Collections.unmodifiableList(children);
    }

    public void addChild(TreeNode child) {
        if (child == null) {
            throw new IllegalArgumentException("Child cannot be null.");
        }

        children.add(child);
    }

    public boolean isRawMaterial() {
        return children.isEmpty();
    }
    //Child size not necessary, but nice
    @Override
    public String toString() {
       return String.format("NAME: %s | ID: %s | SUB-INGREDIENTS: %d", name, id, children.size());
    }
}