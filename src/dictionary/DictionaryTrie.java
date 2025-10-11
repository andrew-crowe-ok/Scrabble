/**
 * Andrew Crowe
 * 9/27/2025
 *
 * This class contains all TrieNodes
 * that make up this dictionary.
 */

package dictionary;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DictionaryTrie {

    private final TrieNode root;

    // Constructor
    protected DictionaryTrie() {
        root = new TrieNode();
    }

    /**
     * Builds the dictionary by inserting a word.
     * @param word string
     */
    protected void insert(String word) {

        TrieNode current = root;
        for (char ch : word.toCharArray()) {
            /*
            Get the current node's children.
            If the character is not a child,
            create a new node for it.
             */
            current = current.getChildren().
                    computeIfAbsent(ch, c -> new TrieNode());
        }
        current.setEndOfWord(true);
    }

    /**
     * Determins if a given word is in this dictionary.
     * @param word string
     * @return boolean
     */
    protected boolean search(String word) {
        TrieNode node = findNode(word);
        return node != null && node.isEndOfWord();
    }

    /**
     * Determins if a given prefix of a word is in this dictionary.
     * @param prefix string
     * @return boolean
     */
    protected boolean startsWith(String prefix) {
        return findNode(prefix) != null;
    }

    protected TrieNode findNode(String str) {
        TrieNode current = root;
        for (char ch : str.toCharArray()) {
            TrieNode node = current.getChildren().get(ch);
            if (node == null) {
                return null;
            }
            current = node;
        }
        return current;
    }

    protected TrieNode getRoot() {
        return this.root;
    }

    private void collectWords
            (TrieNode node, String prefix, List<String> words)
    {
        if (node.isEndOfWord()) {
            words.add(prefix);
        }

        for (Map.Entry<Character, TrieNode>
                entry : node.getChildren().entrySet()) {
                collectWords(entry.getValue(),
                prefix + entry.getKey(), words);
        }
    }

    private List<String> getAllWords() {
        List<String> words = new ArrayList<>();
        collectWords(root, "", words);
        return words;
    }
}
