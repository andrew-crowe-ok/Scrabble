import javafx.util.Pair;

import java.util.ArrayList;

public class WordGraphNode {

    private boolean endOfWord = false;
    private boolean startOfWord = false;
    private boolean newestTile;
    private Character letter;
    private final BoardTile boardTile;
    private final Coordinate vertex;
    private final WordGraph graph;
    private final Board board;

    // Adjacents
    private WordGraphNode up = null;
    private WordGraphNode right = null;
    private WordGraphNode down = null;
    private WordGraphNode left = null;
    private final ArrayList<Word> partOfWords = new ArrayList<>();

    public WordGraphNode(Board board, WordGraph graph, Coordinate vertex) {
        this.board = board;
        this.graph = graph;
        this.vertex = vertex;
        this.boardTile = board.boardTileAt(vertex);
        //boardTile.linkWordGraphNode();
    }

    public boolean getNewStatus() {
        return newestTile;
    }

    public void notNew() {
        newestTile = false;
    }

    public int[] getDistanceToEdges(Board board) {

        int dimension = board.getDimension();
        int distanceUp = dimension - boardTile.getCoordinate().y();
        int distanceRight = dimension - boardTile.getCoordinate().x();
        int distanceDown = dimension
                - (dimension - boardTile.getCoordinate().y());;
        int distanceLeft = dimension
                - (dimension - boardTile.getCoordinate().x());

        return new int[] {distanceUp,distanceRight,distanceDown,distanceLeft};
    }

    public void setAdjacents(Board board, WordGraph graph) {

        Coordinate upCoord =
                board.getCoordinate(new Pair<>(vertex.x(),vertex.y() + 1));
        Coordinate rightCoord =
                board.getCoordinate(new Pair<>(vertex.x() + 1,vertex.y()));
        Coordinate downCoord =
                board.getCoordinate(new Pair<>(vertex.x(),vertex.y() - 1));
        Coordinate leftCoord =
                board.getCoordinate(new Pair<>(vertex.x() - 1,vertex.y()));

        if (graph.hasNodeAt(upCoord)) {
            up = graph.getNodeAt(upCoord);
        }
        if (graph.hasNodeAt(rightCoord)) {
            right = graph.getNodeAt(rightCoord);
        }
        if (graph.hasNodeAt(downCoord)) {
            down = graph.getNodeAt(downCoord);
        }
        if (graph.hasNodeAt(leftCoord)) {
            left = graph.getNodeAt(leftCoord);
        }
    }

    public void toggleEndOfWord() {
        endOfWord = !endOfWord;
    }

    public void toggleStartOfWord() {
        startOfWord = !endOfWord;
    }

    public void setLetter(Character letter) {
        this.letter = letter;
    }

    public Coordinate getVertex() {
        return vertex;
    }

    public Character getLetter() {
        return letter;
    }

    public boolean isStartOfWord() {
        return startOfWord;
    }

    public boolean isEndOfWord() {
        return endOfWord;
    }

    public ArrayList<Word> getPartOfWords() {
        return partOfWords;
    }

    public void partOfWord(Word word) {
        partOfWords.add(word);
    }

    public BoardTile getBoardTile() {
        return boardTile;
    }

    public WordGraphNode up() {
        return up;
    }

    public WordGraphNode right() {
        return right;
    }

    public WordGraphNode down() {
        return down;
    }

    public WordGraphNode left() {
        return left;
    }

    public WordGraph getGraph() {
        return graph;
    }
}
