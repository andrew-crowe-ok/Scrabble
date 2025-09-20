import java.util.HashMap;
import java.util.Map;

public class WordGraph {
    //BoardTile vertex;
    private final WordGraphNode root;
    private static final Map<Coordinate, WordGraphNode>
            vertices = new HashMap<>();

    WordGraph(BoardTile center) {
        this.root = new WordGraphNode(center.getCoordinate());
        //vertex = center;
    }

    public void insert(Word word) {

        WordGraphNode vertex;
        Coordinate start = word.getBegin();
        //Coordinate end = word.getEnd();
        Coordinate xy;
        int boardSize = start.boardSize();

        for (int i = 0; i < word.getLength(); i ++) {

            if (word.getOrientation() == Word.Orientation.VERTICAL) {
                xy = new Coordinate(start.x(), start.y() - i, boardSize);
            }
            else {
                xy = new Coordinate(start.x() + i, start.y(), boardSize);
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

    public static boolean hasNodeAt(Coordinate coordinate) {
        return vertices.containsKey(coordinate);
    }

    public static WordGraphNode getNodeAt(Coordinate coordinate) {
        return vertices.get(coordinate);
    }

    public void setAllAdjacents() {
        for (int i = 0; i < Board.getDimension(); i++) {
            for (int j = 0; j < Board.getDimension(); j++) {
                Coordinate coordinate =
                    new Coordinate(i + 1, j + 1, Board.getDimension());

                if (WordGraph.hasNodeAt(coordinate)) {
                    WordGraph.getNodeAt(coordinate).setAdjacents();
                }
            }
        }
    }

    public WordGraphNode getRoot() {
        return root;
    }
}
