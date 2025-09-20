import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DictionaryTrie {

    private final TrieNode root;

    public DictionaryTrie() {
        root = new TrieNode();
    }

    public void insert(String word) {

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

    public boolean search(String word) {
        TrieNode node = findNode(word);
        return node != null && node.isEndOfWord();
    }

    public boolean startsWith(String prefix) {
        return findNode(prefix) != null;
    }

    private TrieNode findNode(String str) {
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

    public List<String> getAllWords() {
        List<String> words = new ArrayList<>();
        collectWords(root, "", words);
        return words;
    }

    private void collectWords
            (TrieNode node, String prefix, List<String> words) {
        if (node.isEndOfWord()) {
            words.add(prefix);
        }

        for (Map.Entry<Character, TrieNode>
                entry : node.getChildren().entrySet()) {
                collectWords(entry.getValue(),
                prefix + entry.getKey(), words);
        }
    }
}
