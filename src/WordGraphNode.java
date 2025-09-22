import javafx.util.Pair;

import java.util.ArrayList;

public class WordGraphNode {

    private boolean endOfWord = false;
    private boolean startOfWord = false;
    private Character letter;
    private final BoardTile boardTile;
    private final Coordinate vertex;

    // Adjacents
    private WordGraphNode up = null;
    private WordGraphNode right = null;
    private WordGraphNode down = null;
    private WordGraphNode left = null;
    private final ArrayList<Word> partOfWords = new ArrayList<>();

    public WordGraphNode(Coordinate vertex) {
        this.vertex = vertex;
        this.boardTile = Board.boardTileAt(vertex);
        boardTile.linkWordGraphNode();
    }

    public int[] getDistanceToEdges() {

        int dimension = Board.getDimension();
        int distanceUp = dimension - boardTile.getCoordinate().y();
        int distanceRight = dimension - boardTile.getCoordinate().x();
        int distanceDown = dimension
                - (dimension - boardTile.getCoordinate().y());;
        int distanceLeft = dimension
                - (dimension - boardTile.getCoordinate().x());

        return new int[] {distanceUp,distanceRight,distanceDown,distanceLeft};
    }

    public void setAdjacents() {

        Coordinate upCoord =
                Board.getCoordinate(new Pair<>(vertex.x(),vertex.y() + 1));
        Coordinate rightCoord =
                Board.getCoordinate(new Pair<>(vertex.x() + 1,vertex.y()));
        Coordinate downCoord =
                Board.getCoordinate(new Pair<>(vertex.x(),vertex.y() - 1));
        Coordinate leftCoord =
                Board.getCoordinate(new Pair<>(vertex.x() - 1,vertex.y()));

        if (WordGraph.hasNodeAt(upCoord)) {
            up = WordGraph.getNodeAt(upCoord);
        }
        if (WordGraph.hasNodeAt(rightCoord)) {
            right = WordGraph.getNodeAt(rightCoord);
        }
        if (WordGraph.hasNodeAt(downCoord)) {
            down = WordGraph.getNodeAt(downCoord);
        }
        if (WordGraph.hasNodeAt(leftCoord)) {
            left = WordGraph.getNodeAt(leftCoord);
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
}
