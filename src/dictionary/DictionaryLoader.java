/**
 * Andrew Crowe
 * 9/27/2025
 *
 * This class loads a given dictionary file.
 */

package dictionary;

import words.*;
import boards.*;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.*;

public class DictionaryLoader {

    DictionaryTrie dictionaryTrie;

    /**
     * Loads a given dictionary file
     * @param file the string of the file name
     */
    public DictionaryLoader(String file) {

        dictionaryTrie = new DictionaryTrie();

        try {

            Path path = Path.of(file);

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;

                while ((line = br.readLine()) != null) {
                    String word = line.trim().toUpperCase();
                    if (!word.isEmpty()) {
                        dictionaryTrie.insert(word);
                    }
                }
            } catch (InvalidPathException | IOException e) {
                System.err.println(e.getMessage());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Checks if a given word is valid in this dictionary
     * @param word the Word to check
     * @return boolean
     */
    public boolean validWord(Word word) {
        return dictionaryTrie.search(word.getString().toUpperCase());
    }

    /**
     * Alternate method for check word validity
     * @param word a String of the Word to check
     * @return boolean
     */
    public boolean validWord(String word) {
        return dictionaryTrie.search(word.toUpperCase());
    }

    public TrieNode findNode(String prefix) {
        return dictionaryTrie.findNode(prefix);
    }

    public TrieNode getTrieRoot() {
        return dictionaryTrie.getRoot();
    }
}
