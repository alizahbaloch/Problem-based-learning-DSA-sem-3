import java.io.IOException;
import java.util.Scanner;
import java.io.*;
import java.util.*;

class BookData{

    static ArrayList<String> uniqueWords = new ArrayList<>();

    static void loadBook(String filename) throws IOException {

        HashSet<String> words = new HashSet<>();

        BufferedReader reader = new BufferedReader(new FileReader(filename));

        String line;

        while ((line = reader.readLine()) != null) {

            line = line.toLowerCase().replaceAll("[^a-z ]", " ");

            String[] parts = line.split("\\s+");

            for (String word : parts) {
                if (!word.isEmpty()) {
                    words.add(word);
                }
            }
        }

        reader.close();

        uniqueWords.addAll(words);
        Collections.sort(uniqueWords);
    }
}

// Trie Node Structure
class TrieNode {
    TrieNode[] children = new TrieNode[26];
    boolean isEnd = false;
}

public class SimilarWordsSearch {
    static TrieNode root = new TrieNode();

    // Insert words into Trie
    static void insert(String word) {
        TrieNode current = root;
        for (int i = 0; i < word.length(); i++) {
            int index = word.charAt(i) - 'a';
            if (current.children[index] == null) {
                current.children[index] = new TrieNode();
            }
            current = current.children[index];
        }
        current.isEnd = true;
    }

    // display words starting with the given prefix
    static void search(TrieNode node, String word) {
        if (node.isEnd) {
            System.out.println(word);
        }
        for (int i = 0; i < 26; i++) {
            if (node.children[i] != null) {
                search(node.children[i], word + (char)(i + 'a'));
            }
        }
    }

    // Find prefix in Trie
    static void getWordsWithPrefix(String prefix) {
        TrieNode current = root;
        for (int i = 0; i < prefix.length(); i++) {
            int index = prefix.charAt(i) - 'a';
            if (current.children[index] == null) {
                System.out.println("No words found with prefix: " + prefix);
                return;
            }
            current = current.children[index];
        }
        System.out.println("Matching words using Trie:");
        search(current, prefix);
    }

    // Using linear scanning
    static void linearSearch(String prefix) {
        boolean found = false;
        System.out.println("Matching words using linear search");
        for (String word : BookData.uniqueWords) {
            if (word.startsWith(prefix)) {
                System.out.println(word);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No matching words found");
        }
    }

    public static void main(String[] args) {
        try {
            BookData.loadBook("kite_runner.txt");
            // Insert all unique book words into Trie
            for (String word : BookData.uniqueWords) {
                insert(word);
            }
            System.out.println("Total unique words: " + BookData.uniqueWords.size());
            Scanner sc = new Scanner(System.in);
            System.out.println("Enter prefix to search");
            String prefix = sc.nextLine().toLowerCase().replaceAll("[^a-z]", " ");
            getWordsWithPrefix(prefix);
            linearSearch(prefix);
            sc.close();
        } catch (IOException e) {
            System.out.println("Error reading book" + e.getMessage());
        }
    }
}