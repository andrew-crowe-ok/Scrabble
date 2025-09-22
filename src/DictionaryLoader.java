import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class DictionaryLoader {

    DictionaryTrie dictionaryTrie;

    DictionaryLoader(String file) {

        Scanner scanner = new Scanner(System.in);
        dictionaryTrie = new DictionaryTrie();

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
//            System.out.println("Successfully loaded "
//                    + wordCount + " words from " + file + " into the Trie.\n");
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
/*
        List<String> allWords = dictionaryTrie.getAllWords();
        for (String word : allWords) {
            System.out.println(word);
        }
        System.out.println("\nTotal words printed: " + allWords.size());

        System.out.println();
*/
/*
        file = scanner.nextLine();
        while (!Objects.equals(file, "exit")) {
            if (dictionaryTrie.search(file.toUpperCase())) {
                System.out.print("VALID\n");
            }
            else {
                System.out.print("INVALID\n");
            }
            System.out.println();
            file = scanner.nextLine();
        }

 */
    }

    public boolean validWord(Word word) {
//        System.out.println(word.getString());
//        System.out.println(dictionaryTrie.search(word.getString()));
        return dictionaryTrie.search(word.getString().toUpperCase());
    }

    public boolean validWord(String word) {
//        System.out.println(word);
//        System.out.println(dictionaryTrie.search(word));
        return dictionaryTrie.search(word.toUpperCase());
    }
}
