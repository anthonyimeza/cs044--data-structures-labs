import java.util.ArrayList;

// --- Heap Implementation ---
class HeapPriorityQueue<K extends Comparable<K>> {
    private ArrayList<K> heap = new ArrayList<>();

    // Helper methods
    protected int parent(int j) { return (j - 1) / 2; }
    protected int left(int j) { return 2 * j + 1; }
    protected int right(int j) { return 2 * j + 2; }

    public int size() { return heap.size(); }
    public boolean isEmpty() { return heap.isEmpty(); }

    private void swap(int i, int j) {
        K temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }

    public void insert(K key) {
        heap.add(key);
        upheap(heap.size() - 1);
    }

    public K removeMin() {
        if (isEmpty()) return null;
        K answer = heap.get(0);
        // Move last element to root
        K last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            downheap(0);
        }
        return answer;
    }

    public K min() {
        return isEmpty() ? null : heap.get(0);
    }

    private void upheap(int j) {
        // TODO: While j > 0 and parent > child, swap and move up -> Finished
        while (j > 0) {

            int p = parent(j);

            //Stop if parent is less than or equal to child
            if (heap.get(p).compareTo(heap.get(j)) <= 0) {
                break;
            }
            //Swap with parent and continue checking the rest of the parent's index
            swap(p, j);
            j = p;

        }
    }

    private void downheap(int j) {
        // TODO: While j has left child... -> Finished
        while (left(j) < heap.size()) {

            int smChild = left(j);  //Small child is assumed to be left initially
            int r = right(j);

        //If right child exists and is smaller, small child is now right
        if (r < heap.size() && heap.get(r).compareTo(heap.get(smChild)) < 0) {
            smChild = r;
        }

        //Stops if node current node is smaller or equal to the smaller child
        if (heap.get(smChild).compareTo(heap.get(j)) >= 0) {
            break;
        }
        //Swap with smaller child and move down
        swap(j, smChild);
        j = smChild;

        }
    }
}