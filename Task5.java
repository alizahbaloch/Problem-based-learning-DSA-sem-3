import java.io.*;
import java.util.*;

public class Task5{

    static ArrayList<String> words = new ArrayList<>();
    static ArrayList<String> pages = new ArrayList<>();
    static ArrayList<String> uniqueWords = new ArrayList<>();

    static HashMap<String, Integer> frequency = new HashMap<>();

    static HashMap<String, HashMap<String, Integer>> neighbors =
        new HashMap<>();

    static class Node {
        Node[] child = new Node[26];
        boolean end;
    }

    static Node root = new Node();

    static HashMap<String, LinkedList<Integer>> index =
        new HashMap<>();

    // Read the book and prepare words and pages
    static void loadBook() throws IOException {

        BufferedReader br = new BufferedReader(
            new FileReader("kite_runner.txt"));

        HashSet<String> unique = new HashSet<>();
        String line;

        while ((line = br.readLine()) != null) {

            pages.add(line);

            line = line.toLowerCase();
            line = line.replaceAll("[^a-z ]", " ");

            String[] tokens = line.split("\\s+");

            for (String word : tokens) {
                if (!word.isEmpty()) {
                    words.add(word);
                    unique.add(word);
                }
            }
        }

        br.close();

        uniqueWords.addAll(unique);
        Collections.sort(uniqueWords);
    }

    // Calculate used memory in KB
    static long memory() {
        Runtime r = Runtime.getRuntime();
        return (r.totalMemory() - r.freeMemory()) / 1024;
    }

    // Calculate execution time in milliseconds
    static double time(long start) {
        return (System.nanoTime() - start) / 1000000.0;
    }

    // Task 1: Build word frequency
    static void task1() {
        for (String word : words) {
            frequency.put(word, frequency.getOrDefault(word, 0) + 1);
        }
    }

    // Task 2: Build word-neighbor relationships
    static void task2() {
        for (int i = 0; i < words.size() - 1; i++) {

            String a = words.get(i);
            String b = words.get(i + 1);

            neighbors.putIfAbsent(a, new HashMap<>());

            HashMap<String, Integer> map = neighbors.get(a);
            map.put(b, map.getOrDefault(b, 0) + 1);
        }
    }

    // Task 3: Insert words into Trie
    static void insert(String word) {
        Node p = root;

        for (char c : word.toCharArray()) {
            int n = c - 'a';

            if (p.child[n] == null)
                p.child[n] = new Node();

            p = p.child[n];
        }

        p.end = true;
    }

    // Count words below a Trie node
    static int trieCount(Node p) {
        int count = p.end ? 1 : 0;

        for (Node n : p.child) {
            if (n != null)
                count += trieCount(n);
        }

        return count;
    }

    // Search prefix using Trie
    static int trieSearch(String prefix) {
        Node p = root;

        for (char c : prefix.toCharArray()) {
            p = p.child[c - 'a'];

            if (p == null)
                return 0;
        }

        return trieCount(p);
    }

    // Search prefix using linear scanning
    static int linearSearch(String prefix) {
        int count = 0;

        for (String word : uniqueWords) {
            if (word.startsWith(prefix))
                count++;
        }

        return count;
    }

    // Task 4: Build inverted index
    static void buildIndex() {
        for (int i = 0; i < pages.size(); i++) {

            String[] tokens = pages.get(i).toLowerCase()
                .replaceAll("[^a-z ]", " ").split("\\s+");

            HashSet<String> unique = new HashSet<>();

            for (String w : tokens) {
                if (!w.isEmpty())
                    unique.add(w);
            }

            for (String w : unique) {
                index.putIfAbsent(w, new LinkedList<>());
                index.get(w).add(i + 1);
            }
        }
    }

    // Search using inverted index
    static int indexSearch(String word) {
        if (index.containsKey(word))
            return index.get(word).size();

        return 0;
    }

    // Search original book lines without index
    static int rawSearch(String word) {
        int count = 0;

        for (String line : pages) {

            String[] tokens = line.toLowerCase()
                .replaceAll("[^a-z ]", " ").split("\\s+");

            for (String w : tokens) {
                if (w.equals(word)) {
                    count++;
                    break;
                }
            }
        }

        return count;
    }

    public static void main(String[] args) {

        try {
            // Load complete book
            System.gc();
            long m0 = memory();
            long t0 = System.nanoTime();

            loadBook();

            double loadTime = time(t0);
            long loadMemory = memory() - m0;

            // Task 1: Measure frequency structure
            System.gc();
            long m1 = memory();
            long t1 = System.nanoTime();

            task1();

            double time1 = time(t1);
            long mem1 = memory() - m1;

            // Task 2: Measure neighbor structure
            System.gc();
            long m2 = memory();
            long t2 = System.nanoTime();

            task2();

            double time2 = time(t2);
            long mem2 = memory() - m2;

            // Task 3: Build Trie
            for (String w : uniqueWords)
                insert(w);

            String prefix = uniqueWords.get(0).substring(0, 1);

            trieSearch(prefix);
            linearSearch(prefix);

            long t3 = System.nanoTime();

            for (int i = 0; i < 1000; i++)
                trieSearch(prefix);

            double trieTime = time(t3);

            long t4 = System.nanoTime();

            for (int i = 0; i < 1000; i++)
                linearSearch(prefix);

            double linearTime = time(t4);

            // Task 4: Build inverted index
            System.gc();
            long m4 = memory();
            long t5 = System.nanoTime();

            buildIndex();

            double buildTime = time(t5);
            long indexMemory = memory() - m4;

            String word = uniqueWords.get(0);

            indexSearch(word);
            rawSearch(word);

            long t6 = System.nanoTime();

            for (int i = 0; i < 1000; i++)
                indexSearch(word);

            double indexTime = time(t6);

            long t7 = System.nanoTime();

            for (int i = 0; i < 1000; i++)
                rawSearch(word);

            double rawTime = time(t7);

            // Display results
            System.out.println("\nTASK 5: PERFORMANCE RESULTS");

            System.out.printf("Book Loading: %.3f ms, %d KB%n",
                loadTime, loadMemory);

            System.out.printf("Task 1 Frequency: %.3f ms, %d KB%n",
                time1, mem1);

            System.out.printf("Task 2 Neighbors: %.3f ms, %d KB%n",
                time2, mem2);

            System.out.printf("Task 3 Trie Search (1000): %.3f ms%n",
                trieTime);

            System.out.printf("Task 3 Linear Search (1000): %.3f ms%n",
                linearTime);

            System.out.printf("Task 4 Index Building: %.3f ms, %d KB%n",
                buildTime, indexMemory);

            System.out.printf("Task 4 Index Search (1000): %.3f ms%n",
                indexTime);

            System.out.printf("Task 4 Raw Search (1000): %.3f ms%n",
                rawTime);

        } catch (IOException e) {
            System.out.println("Error reading book: " + e.getMessage());
        }
    }
}