/**
 * Andrew Crowe
 * 9/27/2025
 *
 * This class holds information about letters,
 * multipliers, and tile adjacency.
 */

package boards;

import javafx.util.Pair;
import words.WordGraph;
import words.WordGraphNode;

import java.util.Objects;

public class BoardTile {

    private boolean edgeTile;
    private boolean playableTile;
    private boolean emptyTile;
    private boolean isBlank = false;

    private Character letter = null;

    private int wordMult;
    private int letterMult;
    private int scoreValue;

    private final Board board;
    private BoardTile up;
    private BoardTile down;
    private BoardTile left;
    private BoardTile right;

    private final int x;
    private final int y;

    private final Coordinate coordinate;

    private WordGraph wordGraph;
    private WordGraphNode wordGraphNode;

    // Constructor
    BoardTile(Board board, int wordMult,
              int letterMult, Coordinate coordinate) {
        this.wordMult = wordMult;
        this.letterMult = letterMult;
        this.scoreValue = 0;
        this.coordinate = coordinate;
        this.emptyTile = true;
        this.board = board;
        
        x = coordinate.x();
        y = coordinate.y();
        int edge = coordinate.boardSize();

        if (x == 1 || x == edge || y == 1 || y == edge) {

            edgeTile = true;
            playableTile = false;

            if (x == 1) {
                left = null;
            }
            if (x == edge) {
                right = null;
            }
            if (y == 1) {
                down = null;
            }
            if (y == edge) {
                up = null;
            }
        }

//        if (x == 1) {
//            edgeTile = true;
//            playableTile = false;
//            left = null;
//        }
//        else if (x == edge) {
//            edgeTile = true;
//            playableTile = false;
//            right = null;
//        }
//
//        if (y == 1) {
//            edgeTile = true;
//            playableTile = false;
//            down = null;
//        }
//        else if (y == edge) {
//            edgeTile = true;
//            playableTile = false;
//            up = null;
//        }
    }

    //Copy constructor
    public BoardTile
    (BoardTile other, Board newBoard, Coordinate newCoordinate)
    {
        this.edgeTile = other.edgeTile;
        this.playableTile = other.playableTile;
        this.isBlank = other.isBlank;
        this.wordMult = other.wordMult;
        this.letterMult = other.letterMult;
        this.board = newBoard;
        this.x = other.x;
        this.y = other.y;
        this.coordinate = newCoordinate;
        setCharacter(other.getLetter());
    }

    /**
     * Set the WordGraphNode that this tile belongs to.
     */
    public void linkWordGraphNode() {
        this.wordGraphNode = wordGraph.getNodeAt(coordinate);
    }

    public void setAdjacents() {

        int dimension = board.getDimension();

        boolean debug = false;

        if (false) {
            debug = true;
            System.out.println("DEBUG>> SetAdj :: " + this.getCoordinate());
        }
        if (x > 1) {
            if (debug) System.out.println("DEBUG>>   setLeft");
            setLeft();
        }
        if (x < dimension) {
            if (debug) System.out.println("DEBUG>>   setRight");
            setRight();
        }
        if (y > 1) {
            if (debug) System.out.println("DEBUG>>   setDown");
            setDown();
        }
        if (y < dimension) {
            if (debug) System.out.println("DEBUG>>   setUp");
            setUp();
        }
    }

    /**
     * Set the adjacent tiles.
     */
//    public void setAdjacents() {
//
//        Boolean debug = false;
//
//        if (this.getCoordinate().x() == 1) {
//            debug = true;
//            System.out.println("DEBUG>> SetAdj :: " + this.getCoordinate());
//        }
//
//        if (debug) System.out.println("DEBUG>>   SetAdj :: edgeTile " + edgeTile);
//        if (edgeTile) {
//            if (left == null) {
//                if (debug) System.out.println("DEBUG>>   SetAdj :: if left null");
//                if (down ==  null) {
//                    setUp();
//                }
//                else if (up == null) {
//                    setDown();
//                }
//                else {
//                    setUp();
//                    setDown();
//                }
//                setRight();
//            }
//            else if (right == null) {
//                if (debug) System.out.println("DEBUG>>   SetAdj :: elif right null");
//                if (down == null) {
//                    setUp();
//                }
//                else if (up == null) {
//                    setDown();
//                }
//                else {
//                    setUp();
//                    setDown();
//                }
//                setLeft();
//            }
//            else if (down == null) {
//                if (debug) System.out.println("DEBUG>>   SetAdj :: elif down null");
//                setUp();
//                setLeft();
//                setRight();
//            }
//            else if (up == null) {
//                if (debug) System.out.println("DEBUG>>   SetAdj :: elif up null");
//                setDown();
//                setLeft();
//                setRight();
//            }
//        }
//        else {
//            if (debug) System.out.println("DEBUG>>   SetAdj :: else");
//            setUp();
//            setRight();
//            setDown();
//            setLeft();
//        }
//    }

    /**
     * Set the WordGraph that this tile belongs to.
     */
    public void setWordGraph() {
        this.wordGraph = board.getWordGraph();
    }

    /**
     * Sets the letter contained by this tile and its score value.
     * @param letter character
     */
    public void setCharacter(Character letter) {

        this.letter = letter;
        setScoreVal(letter);
        this.emptyTile = (letter == null);
    }

    /**
     * Sets the score value of this tile based on the letter it contains.
     */
    public void setScoreVal(Character letter) {

        if (letter == null) {
            scoreValue = 0;
            return;
        }

        int letterVal = 0;

        char lowerCaseLetter = Character.toLowerCase(letter);

        switch (lowerCaseLetter) {
            case '*' -> letterVal = 0;
            case 'e','a','i','o','n','r','t','l','s','u' -> letterVal = 1;
            case 'd','g' -> letterVal = 2;
            case 'b','c','m','p' -> letterVal = 3;
            case 'f','h','v','w','y' -> letterVal = 4;
            case 'k' -> letterVal = 5;
            case 'j','x' -> letterVal = 8;
            case 'q','z' -> letterVal = 10;
        }

        scoreValue = letterVal * letterMult;
    }

    public void setBlank(boolean isBlank) {
        this.isBlank = isBlank;
    }

    /**
     * Sets this tile to be playable.
     */
    public void setPlayableTile() {
        playableTile = true;
    }

    /**
     * Sets the letter multiplier for this tile
     * @param mult integer
     */
    public void setLetterMult(int mult) {
        letterMult = mult;
    }

    /**
     * Sets the word multiplier for this tile
     * @param mult integer
     */
    public void setWordMult(int mult) {
        wordMult = mult;
    }

    /**
     * Find the distance from this tile to each edge of the board.
     * @return int[4] containing distances in
     * order from 0-3, up, right, left, down.
     */
    public int[] getDistanceToEdges() {

        int dimension = board.getDimension();
        int distanceUp = dimension - this.getCoordinate().y();
        int distanceRight = dimension - this.getCoordinate().x();
        int distanceDown = dimension
                - (dimension - this.getCoordinate().y());
        int distanceLeft = dimension
                - (dimension - this.getCoordinate().x());

        return new int[] {distanceUp,distanceRight,distanceDown,distanceLeft};
    }

    /**
     * Gets the WordGraphNode that shares the
     * same Coordinate object as this tile.
     * @return WordGraphNode object
     */
    public WordGraphNode getWordGraphNode() {
        return wordGraphNode;
    }

    /**
     * Returns the Board that contains this tile.
     * @return Board object
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Returns the letter contained in this tile.
     * @return character
     */
    public Character getLetter() {
        return letter;
    }

    /**
     * Returns the Coordinate object associate with this tile.
     * @return Coordinate object
     */
    public Coordinate getCoordinate() {
        return coordinate;
    }

    /**
     * Returns the word multiplier for this tile.
     * @return integer
     */
    public int getWordMult() {
        return wordMult;
    }

    /**
     * Returns the letter multiplier for this tile.
     * @return integer
     */
    public int getLetterMult() {
        return letterMult;
    }

    /**
     * Returns the score value of this tile.
     * @return integer
     */
    public int getScoreValue() {
        return scoreValue;
    }

    /**
     * The up-adjacent tile to this one.
     * @return Boardtile object
     */
    public BoardTile up() {
        return up;
    }

    /**
     * The right-adjacent tile to this one.
     * @return Boardtile object
     */
    public BoardTile right() {
        return right;
    }

    /**
     * The down-adjacent tile to this one.
     * @return Boardtile object
     */
    public BoardTile down() {
        return down;
    }

    /**
     * The left-adjacent tile to this one.
     * @return Boardtile object
     */
    public BoardTile left() {
        return left;
    }

    public boolean isBlank() {
        return isBlank;
    }

    /**
     * Determines if this tile exists on the edge of the board.
     * @return boolean
     */
    public boolean isEdgeTile() {
        return edgeTile;
    }

    /**
     * Determines if this tile can be used to form a new word.
     * @return boolean
     */
    public boolean isPlayableTile() {
        if (this == null) return false;
        return playableTile;
    }

    /**
     * Determines if this tile has a letter.
     * @return boolean
     */
    public boolean isEmptyTile() {
        return emptyTile;
    }

    /**
     * Prints the contents of this tile.
     */
    public void printTile() {

        if (!emptyTile) {
            System.out.printf(" %c ", letter);
        }
        else if (wordMult > 1) {
            System.out.printf("%d. ", wordMult);
        }
        else if (letterMult > 1) {
            System.out.printf(".%d ", letterMult);
        }
        else {
            System.out.print(".. ");
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        var that = (BoardTile) obj;

//        return Objects.equals(this.letter, that.letter) &&
//                Objects.equals(this.wordMult, that.wordMult) &&
//                Objects.equals(this.letterMult, that.letterMult);
        return Objects.equals(this.coordinate, that.coordinate);
    }

    @Override
    public int hashCode() {
//        return Objects.hash(letter, wordMult, letterMult);
        return Objects.hash(coordinate);
    }

    private void setUp() {
        Coordinate upCoord = board.getCoordinate(new Pair<>(x, y + 1));
        up = board.boardTileAt(upCoord);
    }

    private void setRight() {
        Coordinate rightCoord = board.getCoordinate(new Pair<>(x + 1, y));
        right = board.boardTileAt(rightCoord);
    }

    private void setDown() {
        Coordinate downCoord = board.getCoordinate(new Pair<>(x, y - 1));
        down = board.boardTileAt(downCoord);
    }

    private void setLeft() {
        Coordinate leftCoord = board.getCoordinate(new Pair<>(x - 1, y));
        left = board.boardTileAt(leftCoord);
    }

    // for debug
    private void printCoordinate() {
        String coordinate
                = " (" + this.coordinate.x() + "," + this.coordinate.y() + ") ";
        System.out.printf("%10s", coordinate);
    }
}
