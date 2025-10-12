/**
 * Andrew Crowe
 * 9/27/2025
 *
 * This class contains information related to words including
 * whether it is a valid dictionary word and a valid legal move.
 * Contains characters of the word, coordinates for each character,
 * and an array of WordGraphNodes corresponding to the characters.
 */

package words;

import boards.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

public class Word {
    public enum Orientation {HORIZONTAL, VERTICAL}

    private final Character[] word;
    private final Board board;
    private final int length;
    private int scoreVal = 0;
    private final Coordinate begin;
    private final Coordinate end;
    private final Orientation orientation;
    private boolean validWord = false;
    private final ArrayList<WordGraphNode> nodePointers = new ArrayList<>();

    // Constructor
    public Word
    (Board board, Character[] word, Coordinate begin, Coordinate end)
    {
        length = word.length;
        this.word = word;
        this.begin = begin;
        this.end = end;
        this.board = board;

        if (begin.y() == end.y()) {
            this.orientation = Orientation.HORIZONTAL;
        } else {
            this.orientation = Orientation.VERTICAL;
        }
    }

    // Copy constructor
    public Word(Word other, Board newBoard) {
        this.word = Arrays.copyOf(other.word, other.word.length);
        this.board = newBoard;
        this.length = other.length;
        this.scoreVal = other.scoreVal;
        this.begin = new Coordinate(other.begin);
        this.end = new Coordinate(other.end);
        this.orientation = other.orientation;
        this.validWord = other.validWord;

        for (WordGraphNode node : other.nodePointers) {
            this.nodePointers.add
                (newBoard.getWordGraph().getNodeAt(node.getCoordinate()));
        }
    }

    /**
     * Returns the List of WordGraphNodes associated with this word.
     * @return ArrayList of WordGraphNodes
     */
    public ArrayList<WordGraphNode> getNodePointers() {
        return nodePointers;
    }

    /**
     * Returns this word as a string
     * @return string
     */
    public String getString() {

        StringBuilder charToWord = new StringBuilder();
        for (int i = 0; i < length; i++) {
            charToWord.append(word[i]);
        }
        return charToWord.toString().toUpperCase();
    }

    /**
     * Returns this word as an array of characters
     * @return character array
     */
    public Character[] getCharArray() {
        return word;
    }

    /**
     * Returns the length of this word.
     * @return integer
     */
    public int getLength() {
        return length;
    }

    /**
     * Returns the Coordinate of the first letter of this word.
     * @return Coordinate object
     */
    public Coordinate getBegin() {
        return begin;
    }

    /**
     * Returns the Coordinate of the last letter of this word.
     * @return Coordinate object
     */
    public Coordinate getEnd() {
        return end;
    }

    /**
     * Returns the orientation of this word on the board.
     * @return Orientation enum object
     */
    public Orientation getOrientation() {
        return orientation;
    }

    /**
     * Returns the score value of this word.
     * @return integer
     */
    public int getScoreVal() {
        return this.scoreVal;
    }

    /**
     * Determines if this is a valid dictionary word.
     * @return boolean
     */
    public boolean isValidWord() {
        return validWord;
    }

    /**
     * Determines if this is a valid word with respect to Scrabble rules.
     */
    public void setValidWord() {

        validWord = board.legalMove(this);
//      if (!validWord) board.getWordGraph().containsInvalidWord();
        if (validWord) board.setPlayableTiles(this);
    }

    /**
     * Sets the score value for this word.
     * @param scoreVal The integer score to set.
     */
    public void setScoreVal(int scoreVal) {
        this.scoreVal = scoreVal;
    }

    /**
     * Compares this Word to another object for equality.
     * Two Words are considered equal if they have the same beginning and ending coordinates.
     * @param obj The object to compare with this Word.
     * @return true if the objects are equal, false otherwise.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        var that = (Word) obj;

        return Objects.equals(this.begin, that.begin) &&
                Objects.equals(this.end, that.end);
    }

    /**
     * Returns a hash code value for the Word.
     * The hash code is based on the beginning and ending coordinates.
     * @return a hash code value for this object.
     */
    @Override
    public int hashCode() {
        return Objects.hash(begin, end);
    }

    protected void addNodePointer(WordGraphNode node) {
        this.nodePointers.add(node);
    }
}
