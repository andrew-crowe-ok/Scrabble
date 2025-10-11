/**
 * Andrew Crowe
 * 9/27/2025
 *
 * A node in the Dictionary Trie
 */

package dictionary;

import java.util.Map;
import java.util.TreeMap;

public class TrieNode {

    // Each child represents a character in the alphabet.
    private final Map<Character, TrieNode> children;

    private boolean endOfWord;

    // Constructor
    public TrieNode() {
        children = new TreeMap<>();
        endOfWord = false;
    }

    /**
     * Contains all child nodes
     * @return TreeMap
     */
    public Map<Character, TrieNode> getChildren() {
        return children;
    }

    /**
     * Determines if this node is the end of a valid dictionary word
     * @return boolean
     */
    public boolean isEndOfWord() {
        return endOfWord;
    }

    /**
     * Sets this node to be the end of a valid dictionary word
     * @param endOfWord boolean
     */
    public void setEndOfWord(boolean endOfWord) {
        this.endOfWord = endOfWord;
    }
}