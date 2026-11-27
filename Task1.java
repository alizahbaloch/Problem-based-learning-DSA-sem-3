import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;

public class Task1 {
    public static void main(String[] args) {
        
        ArrayList<String> words = new ArrayList<>();
        HashMap<String, Integer> frequencyMap = new HashMap<>();
        String fileName = "kite_runner.txt";

        try {
            BufferedReader br = new BufferedReader(new FileReader(fileName));
            String line;

            while ((line = br.readLine()) != null) {
                line = line.toLowerCase();
                // Convert text to lowercase
                
                line = line.replaceAll("[^a-z A-Z]", " ");
                // Remove punctuation and special characters
                
                String[] tokens = line.split("\\s+");
                // split into words

                for (String word : tokens) {
                    if (word.isEmpty()) {
                        continue; // edge case
                    }
                    words.add(word);
                    // store word in ArrayList
                    
                    frequencyMap.put(word,
                        frequencyMap.getOrDefault(word, 0) + 1);
                    // count frequency
                }
            }
            br.close();

            int totalWords = words.size();
            // Total word count
            
            int UniqueWords = frequencyMap.size();
            // Unique word count

            // Optional print to check
            System.out.println("Total Words: " + totalWords);
            System.out.println("Unique Words: " + UniqueWords);
            System.out.println(frequencyMap);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}