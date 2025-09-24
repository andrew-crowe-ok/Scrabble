import javafx.util.Pair;

import java.util.Objects;

public class BoardTile {

    private boolean edgeTile;
    private boolean playableTile;
    private boolean emptyTile;

    private Character letter = null;

    private int wordMult = 1;
    private int letterMult = 1;
    private int scoreValue = 1;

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

    BoardTile(Board board, int wordMult,
              int letterMult, Coordinate coordinate) {
        this.wordMult = wordMult;
        this.letterMult = letterMult;
        this.scoreValue = letterMult * -1;  // needs work
        this.coordinate = coordinate;
        this.emptyTile = true;
        this.board = board;
        
        x = coordinate.x();
        y = coordinate.y();
        int edge = coordinate.boardSize();
        
        if (x == 1) {
            edgeTile = true;
            playableTile = false;
            left = null;
            // right = ;
        }
        else if (x == edge) {
            edgeTile = true;
            playableTile = false;
            right = null;
            // left = ;
        }
        
        if (y == 1) {
            edgeTile = true;
            playableTile = false;
            down = null;
        }
        else if (y == edge) {
            edgeTile = true;
            playableTile = false;
            up = null;
        }
    }

    public void setAdjacents() {
        if (edgeTile) {
            if (left == null) {
                if (down ==  null) {
                    setUp();
                }
                else if (up == null) {
                    setDown();
                }
                else {
                    setUp();
                    setDown();
                }
                setRight();
            }
            else if (right == null) {
                if (down == null) {
                    setUp();
                }
                else if (up == null) {
                    setDown();
                }
                else {
                    setUp();
                    setDown();
                }
                setLeft();
            }
            else if (down == null) {
                setUp();
                setLeft();
                setRight();
            }
            else if (up == null) {
                setDown();
                setLeft();
                setRight();
            }
        }
        else {
            setUp();
            setRight();
            setDown();
            setLeft();
        }
    }

    public void linkWordGraphNode() {
        this.wordGraphNode = wordGraph.getNodeAt(coordinate);
    }

    public void setWordGraph() {
        this.wordGraph = board.getWordGraph();;
    }

    public WordGraphNode getWordGraphNode() {
        return wordGraphNode;
    }

    public BoardTile up() {
        return up;
    }

    public BoardTile right() {
        return right;
    }

    public BoardTile down() {
        return down;
    }

    public BoardTile left() {
        return left;
    }

    public void setCharacter(Character c) {
        letter = c;
        emptyTile = false;
    }

    public void setPlayableTile() {
        playableTile = true;
    }

    public boolean isEdgeTile() {
        return edgeTile;
    }

    public boolean isPlayableTile() {
        return playableTile;
    }

    public boolean isEmptyTile() {
        return emptyTile;
    }

    public Character getLetter() {
        return letter;
    }

    public Coordinate getCoordinate() {
        return coordinate;
    }

    public int getWordMult() {
        return wordMult;
    }

    public int getLetterMult() {
        return letterMult;
    }

    public int getScoreValue() {
        return scoreValue;
    }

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

    public void setLetterMult(int mult) {
        letterMult = mult;
    }

    public void setWordMult(int mult) {
        wordMult = mult;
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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        var that = (BoardTile) obj;

        return Objects.equals(this.letter, that.letter) &&
                Objects.equals(this.wordMult, that.wordMult) &&
                Objects.equals(this.letterMult, that.letterMult);
    }

    @Override
    public int hashCode() {
        return Objects.hash(letter, wordMult, letterMult);
    }

    // for debug
    public void printCoordinate() {
        String coordinate = " (" + this.coordinate.x() + "," + this.coordinate.y() + ") ";
        System.out.printf("%10s", coordinate);
    }
}
