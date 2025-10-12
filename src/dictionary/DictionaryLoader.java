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
     * Returns the score value for a given letter.
     * @param letter The character whose value is to be determined.
     * @return The integer score value of the letter.
     */
    public int getLetterValue(Character letter) {
        if (letter == null) return 0;

        char lowerCaseLetter = Character.toLowerCase(letter);
        return switch (lowerCaseLetter) {
            case 'e', 'a', 'i', 'o', 'n', 'r', 't', 'l', 's', 'u' -> 1;
            case 'd', 'g' -> 2;
            case 'b', 'c', 'm', 'p' -> 3;
            case 'f', 'h', 'v', 'w', 'y' -> 4;
            case 'k' -> 5;
            case 'j', 'x' -> 8;
            case 'q', 'z' -> 10;
            default -> 0;
        };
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

    /**
     * Finds the TrieNode corresponding to the end of a given string.
     * @param prefix The string to search for in the trie.
     * @return The TrieNode at the end of the string, or null if not found.
     */
    public TrieNode findNode(String prefix) {
        return dictionaryTrie.findNode(prefix);
    }

    /**
     * Returns the root node of the dictionary trie.
     * @return The root TrieNode.
     */
    public TrieNode getTrieRoot() {
        return dictionaryTrie.getRoot();
    }
}
