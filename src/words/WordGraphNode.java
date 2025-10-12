/**
 * Andrew Crowe
 * 9/27/2025
 *
 * This class is a single node of the WordGraph.
 */

package words;

import boards.*;

import javafx.util.Pair;
import java.util.ArrayList;

public class WordGraphNode {

    private boolean endOfWord = false;
    private boolean startOfWord = false;
    private boolean newestTile;
    private Character letter;
    private final BoardTile boardTile;
    private final Coordinate coordinate;
    private final WordGraph graph;
    private final Board board;

    // Adjacents
    private WordGraphNode up = null;
    private WordGraphNode right = null;
    private WordGraphNode down = null;
    private WordGraphNode left = null;
    private final ArrayList<Word> partOfWords = new ArrayList<>();

    // Constructor
    public WordGraphNode(Board board, WordGraph graph, Coordinate vertex) {
        this.board = board;
        this.graph = graph;
        this.coordinate = vertex;
        this.boardTile = board.boardTileAt(vertex);
    }

    // Copy constructor
    public WordGraphNode(WordGraphNode other, Board newBoard, WordGraph newGraph, Coordinate newCoordinate) {
        this.endOfWord = other.endOfWord;
        this.startOfWord = other.startOfWord;
        this.newestTile = other.newestTile;
        this.letter = other.letter;
        this.boardTile = newBoard.boardTileAt(newCoordinate);
        this.coordinate = newCoordinate;
        this.graph = newGraph;
        this.board = newBoard;
    }

    /**
     * Find the distance from this node to each edge of the board.
     * @param board Board whose graph this node belongs to.
     * @return int[4] containing distances in
     * order from 0-3, up, right, left, down.
     */
    public int[] getDistanceToEdges(Board board) {

        int dimension = board.getDimension();
        int distanceUp = dimension - boardTile.getCoordinate().y();
        int distanceRight = dimension - boardTile.getCoordinate().x();
        int distanceDown = dimension
                - (dimension - boardTile.getCoordinate().y());
        int distanceLeft = dimension
                - (dimension - boardTile.getCoordinate().x());

        return new int[] {distanceUp,distanceRight,distanceDown,distanceLeft};
    }

    /**
     * Sets all adjacent nodes.
     * @param board the Board whose WordGraph this node belongs to
     * @param graph the WordGraph this node belongs to
     */
    protected void setAdjacents(Board board, WordGraph graph) {

        Coordinate upCoord =
                board.getCoordinate(new Pair<>(coordinate.x(), coordinate.y() + 1));
        Coordinate rightCoord =
                board.getCoordinate(new Pair<>(coordinate.x() + 1, coordinate.y()));
        Coordinate downCoord =
                board.getCoordinate(new Pair<>(coordinate.x(), coordinate.y() - 1));
        Coordinate leftCoord =
                board.getCoordinate(new Pair<>(coordinate.x() - 1, coordinate.y()));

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

    /**
     * Switches whether this node is the end of a word
     */
    protected void toggleEndOfWord() {
        endOfWord = !endOfWord;
    }

    /**
     * Switches whether this node is the start of a word
     */
    protected void toggleStartOfWord() {
        startOfWord = !endOfWord;
    }

    /**
     * Sets the letter associated with this node
     * @param letter character
     */
    protected void setLetter(Character letter) {
        this.letter = letter;
    }

    /**
     * Returns the Coordinate associated with this node.
     * @return Coordinate object
     */
    public Coordinate getCoordinate() {
        return coordinate;
    }

    /**
     * Returns the letter associate with this node.
     * @return character
     */
    public Character getLetter() {
        return letter;
    }

    /**
     * Determines if this node is the start of a word.
     * @return boolean
     */
    public boolean isStartOfWord() {
        return startOfWord;
    }

    /**
     * Determins if this node is the end of a word.
     * @return boolean
     */
    public boolean isEndOfWord() {
        return endOfWord;
    }

    /**
     * Returns List of Words that this node belongs to.
     * @return ArrayList of Words
     */
    public ArrayList<Word> getPartOfWords() {
        return partOfWords;
    }

    /**
     * Adds a new Word to the list of Words that this node belongs to.
     * @param word Word object
     */
    protected void partOfWord(Word word) {
        partOfWords.add(word);
    }

    /**
     * Returns the BoardTile associate with this node.
     * @return BoardTile object
     */
    public BoardTile getBoardTile() {
        return boardTile;
    }

    /**
     * Returns the up-adjacent node.
     * @return WordGraphNode object
     */
    public WordGraphNode up() {
        return up;
    }

    /**
     * Returns the right-adjacent node.
     * @return WordGraphNode object
     */
    public WordGraphNode right() {
        return right;
    }

    /**
     * Returns the down-adjacent node.
     * @return WordGraphNode object
     */
    public WordGraphNode down() {
        return down;
    }

    /**
     * Returns the left-adjacent node.
     * @return WordGraphNode object
     */
    public WordGraphNode left() {
        return left;
    }

    /**
     * Returns the WordGraph that this node belongs to.
     * @return WordGraph object
     */
    public WordGraph getGraph() {
        return graph;
    }

    private boolean getNewStatus() {
        return newestTile;
    }

    private void notNew() {
        newestTile = false;
    }
}
