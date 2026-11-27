import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Scanner;
import java.io.*;
import java.util.*;

class BookDataa {

    static ArrayList<String> uniqueWords = new ArrayList<>();
    static ArrayList<String> pages = new ArrayList<>();

    static void loadBook(String filename) throws IOException {

        HashSet<String> words = new HashSet<>();

        BufferedReader reader = new BufferedReader(new FileReader(filename));

        String line;

        while ((line = reader.readLine()) != null) {

            pages.add(line);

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

public class Task4{
    static HashMap<String, LinkedList<Integer>> index = new HashMap<>();

    // Helper method to split line into words
    static String[] getWords(String line) {
        return line.toLowerCase().replaceAll("[^a-z]", " ").trim().split("\\s+");
    }

    // Build inverted index using the complete book
    static void buildIndex() {
        for (int i = 0; i < BookDataa.pages.size(); i++) {
            String line = BookDataa.pages.get(i);
            int pageNumber = i + 1;
            String[] words = getWords(line);

            // get all words from current page
            HashSet<String> wordsOnPage = new HashSet<>();
            for (String word : words) {
                if (!word.isEmpty()) {
                    wordsOnPage.add(word);
                }
            }

            for (String word : wordsOnPage) {
                index.putIfAbsent(word, new LinkedList<>());
                index.get(word).add(pageNumber);
            }
        }
    }

    // Search for a word within the given page range using the index
    static void searchInPageRange(String word, int startPage, int endPage) {
        if (!index.containsKey(word)) {
            System.out.println("Word not found");
            return;
        }
        boolean found = false;
        for (int page : index.get(word)) {
            if (page >= startPage && page <= endPage) {
                System.out.println("Found on Page" + page);
                found = true;
            }
        }
        if (!found) {
            System.out.println("Word not found in this range");
        }
    }

    // search Original book lines without using the index
    static void rawTextSearch(String word, int startPage, int endPage) {
        boolean found = false;
        for (int i = startPage - 1; i < endPage && i < BookDataa.pages.size(); i++) {
            if (i < 0) {
                continue;
            }
            String[] words = getWords(BookDataa.pages.get(i));
            for (String currentWord : words) {
                if (currentWord.equals(word)) {
                    System.out.println("Found on page:" + (i + 1));
                    found = true;
                    break;
                }
            }
        }
        if (!found) {
            System.out.println("Word not found in this range");
        }
    }

    public static void main(String[] args) {
        try {
            BookDataa.loadBook("kite_runner.txt");
            buildIndex();
            Scanner sc = new Scanner(System.in);

            System.out.println("Enter word to search");
            String word = sc.nextLine().toLowerCase().replaceAll("[^a-z]", " ");

            System.out.println("Enter starting page number");
            int startPage = sc.nextInt();

            System.out.println("Enter ending page number");
            int endPage = sc.nextInt();

            if (startPage < 1 || endPage < startPage || endPage > BookDataa.pages.size()) {
                System.out.println("Invalid page range");
            } else {
                System.out.println("\n Inverted Index search:");
                searchInPageRange(word, startPage, endPage);

                System.out.println("\nRaw Text search");
                rawTextSearch(word, startPage, endPage);
            }

            sc.close();
        } catch (IOException e) {
            System.out.println("Error reading book" + e.getMessage());
        }
    }
}