import java.util.HashMap;

public class Task2{
    public static void main(String[] args) {

        String[] words = {"blue", "kite", "winning", "kite", "tournament"};
        // sample words from text

        HashMap<String, HashMap<String, Integer>> neighbors = new HashMap<>();
        /* Outer HashMap: key = Current word
           Value = Another HashMap storing neighbor words and frequencies */

        for (int i = 0; i < words.length - 1; i++) {
            // Traverse array & create word-to-word connections
            String current = words[i]; // Current word
            String next = words[i + 1]; // Immediate next word

            neighbors.putIfAbsent(current, new HashMap<>());
            // If current word is not already present, create an empty HashMap for its neighbors

            HashMap<String, Integer> temp = neighbors.get(current);
            // Get neighbor hashmap of current word
            
            temp.put(next, temp.getOrDefault(next, 0) + 1);
            // Increase frequency of next word, if next word does not exist, start from 0.
        }

        System.out.println("Neighbors of kite: \n");
        System.out.println(neighbors.get("kite"));
        // Print all neighbours of word kite
    }
}

// Output:
// Neighbors of kite:
// {winning=1, tournament=1} {
    

