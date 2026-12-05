import java.util.Iterator;
import java.util.LinkedList;

// --- 4. Implementation 2: Sorted List (LinkedList) ---
// Insert: O(n) | RemoveMin: O(1)
class SortedListPQ<K extends Comparable<K>, V> implements PriorityQueue<K, V> {
    private LinkedList<MyEntry<K, V>> list = new LinkedList<>();

    public boolean isEmpty() { return list.isEmpty(); }

    public void insert(K key, V value) {
        MyEntry<K, V> newEntry = new MyEntry<>(key, value);
        // TODO: Find the correct insertion point to maintain sorted order by key (O(n)) -> Finished
        //Using Iterator to scan the list and track inserted index
        Iterator<MyEntry<K, V>> iter = list.iterator();
        int index = 0;

        // Hint: Iterate and use list.add(index, newEntry) when list.get(index) > newEntry
        while(iter.hasNext()){

            MyEntry<K, V> current = iter.next();
            //Inserts before the first element that's larger than newEntry
            if (current.compareTo(newEntry) > 0){
                list.add(index, newEntry);
                return;
            }
            index++;
        }
        // Default insert at end if it's the largest
        list.addLast(newEntry);
    }

    public MyEntry<K, V> min() {
        return isEmpty() ? null : list.getFirst(); // O(1)
    }

    public MyEntry<K, V> removeMin() {
        return isEmpty() ? null : list.removeFirst(); // O(1)
    }
}