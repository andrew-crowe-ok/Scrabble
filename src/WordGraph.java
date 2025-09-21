import javafx.util.Pair;

import java.util.HashMap;
import java.util.Map;

public class WordGraph {

    private final WordGraphNode root;
    private static final Map<Coordinate, WordGraphNode>
            vertices = new HashMap<>();

    WordGraph(BoardTile center) {
        this.root = new WordGraphNode(center.getCoordinate());
    }

    public void insert(Word word) {

        Coordinate xy;
        Coordinate start = word.getBegin();
        WordGraphNode vertex;
        int startX = start.x();
        int startY = start.y();
        boolean vertical = word.getOrientation() == Word.Orientation.VERTICAL;

        for (int i = 0; i < word.getLength(); i ++) {

            if (vertical) {
                Pair<Integer, Integer> vertCoord =
                        new Pair<>(startX, startY - i);
                xy = Board.getCoordinate(vertCoord);
            } else {
                Pair<Integer,Integer> horizCoord =
                        new Pair<>(startX + i, startY);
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

            if (i == 0) {
                vertex.setStartOfWord();
            }
            else if (i == word.getLength()) {
                vertex.setEndOfWord();
            }
        }
    }

    public void readBoard() {
    }

    public static boolean hasNodeAt(Coordinate coordinate) {
        return vertices.containsKey(coordinate);
    }

    public static WordGraphNode getNodeAt(Coordinate coordinate) {
        return vertices.get(coordinate);
    }

    public void setAllAdjacents() {
        for (int i = 0; i < Board.getDimension(); i++) {
            for (int j = 0; j < Board.getDimension(); j++) {

                Pair<Integer,Integer> xy = new Pair<>(i + 1, j + 1);

                if (WordGraph.hasNodeAt(Board.getCoordinate(xy))) {
                    WordGraph.getNodeAt(Board.getCoordinate(xy)).setAdjacents();
                }
            }
        }
    }

    public WordGraphNode getRoot() {
        return root;
    }
}
