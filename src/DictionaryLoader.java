import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class DictionaryLoader {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        String file = "";

        while (!Objects.equals(file,"exit program")) {

            file = scanner.nextLine();
            Trie dictionaryTrie = new Trie();

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                int wordCount = 0;
                while ((line = br.readLine()) != null) {
                    String word = line.trim().toUpperCase();
                    if (!word.isEmpty()) {
                        dictionaryTrie.insert(word);
                        wordCount++;
                    }
                }
                System.out.println("Successfully loaded "
                        + wordCount + " words into the Trie.");
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }

            List<String> allWords = dictionaryTrie.getAllWords();
            for (String word : allWords) {
                System.out.println(word);
            }
            System.out.println("\nTotal words printed: " + allWords.size());

            System.out.println();
            file = scanner.nextLine();
            while (!Objects.equals(file, "exit search")) {
                if (dictionaryTrie.search(file.toUpperCase())) {
                    System.out.print("VALID\n");
                }
                else {
                    System.out.print("INVALID\n");
                }
                System.out.println();
                file = scanner.nextLine();
            }
        }
    }
}
