import javafx.util.Pair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class WordGraph {

    private final WordGraphNode root;
    private static boolean containsInvalidWord = false;
    private final ArrayList<Word> allWords = new ArrayList<>();
    private static final Map<Coordinate, WordGraphNode>
            vertices = new HashMap<>();

    WordGraph(BoardTile center) {
        this.root = new WordGraphNode(center.getCoordinate());
    }

    public void insert(Word word) {

        Coordinate xy;
        Coordinate start = word.getBegin();
        WordGraphNode vertex;
        int x = start.x();
        int y = start.y();
        boolean vertical = word.getOrientation() == Word.Orientation.VERTICAL;

        for (int i = 0; i < word.getLength(); i ++) {

            if (vertical) {
                Pair<Integer, Integer> vertCoord =
                        new Pair<>(x, y - i);
                xy = Board.getCoordinate(vertCoord);
            }
            else {
                Pair<Integer,Integer> horizCoord =
                        new Pair<>(x + i, y);
                xy = Board.getCoordinate(horizCoord);
            }

            if (!vertices.containsKey(xy)) {
                vertex = new WordGraphNode(xy);
                vertex.setLetter(word.getCharArray()[i]);
                vertex.setAdjacents();
                vertices.put(xy, vertex);
            }
            else {
                vertex = vertices.get(xy);
            }

            vertex.partOfWord(word);
            word.addNodePointer(vertex);

            if (i == 0 && !vertex.isStartOfWord()) {
                vertex.toggleStartOfWord();
            }
            else if (i == word.getLength() && !vertex.isEndOfWord()) {
                vertex.toggleEndOfWord();
            }
            else {
                if (vertex.isStartOfWord()) {
                    vertex.toggleStartOfWord();
                }
                if (vertex.isEndOfWord()) {
                    vertex.toggleEndOfWord();
                }
            }
        }
        setAllAdjacents();
//System.out.println(allWords.size());
//System.out.println(word.getString());
        allWords.add(word);
//System.out.println(allWords.size());
    }

    public WordGraphNode readGraph(Word word, int i) {
        WordGraphNode node;
        if (word.getOrientation() == Word.Orientation.VERTICAL) {
            return getNodeAt(Board.getCoordinate(
                    new Pair<>(word.getBegin().x(), word.getBegin().y() - i)));
        }
        else {
            return getNodeAt(Board.getCoordinate(
                    new Pair<>(word.getBegin().x() + i, word.getBegin().y())));
        }
    }

    public boolean containsWord(Word word) {
        return allWords.contains(word);
    }

    public static void containsInvalidWord() {
        containsInvalidWord = true;
    }

    public boolean getContainsInvalidWord() {
        return containsInvalidWord;
    }

    public ArrayList<Word> getAllWords() {
        return allWords;
    }

    public WordGraphNode getRoot() {
        return root;
    }

    public static boolean hasNodeAt(Coordinate coordinate) {
        return vertices.containsKey(coordinate);
    }

    public static WordGraphNode getNodeAt(Coordinate coordinate) {
        return vertices.get(coordinate);
    }

    private void setAllAdjacents() {
        for (int i = 0; i < Board.getDimension(); i++) {
            for (int j = 0; j < Board.getDimension(); j++) {

                Pair<Integer,Integer> xy = new Pair<>(i + 1, j + 1);

                if (WordGraph.hasNodeAt(Board.getCoordinate(xy))) {
                    WordGraph.getNodeAt(Board.getCoordinate(xy)).setAdjacents();
                }
            }
        }
    }
}
