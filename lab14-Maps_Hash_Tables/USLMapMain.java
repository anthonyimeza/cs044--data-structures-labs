
public class USLMapMain {
    public static void main(String[] args) {
        MapADT<Integer, String> map = new UnsortedListMap<>();

        //Map Puts
        System.out.println("Doing: put(5, A) -> " + map.put(5, "A"));   //should be null
        System.out.println("Doing: put(7, B) -> " + map.put(7, "B"));   //should be null
        System.out.println("Doing: put(2, C) -> " + map.put(2, "C"));   //should be null
        System.out.println("Doing: put(2, E) -> " + map.put(2, "E"));   //should be C
        System.out.println("Doing: get(7) -> " + map.get(7));   //should be B
        System.out.println("Doing: remove(5) -> " + map.remove(5)); //should be A


    }
}
