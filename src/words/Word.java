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
import java.util.Objects;

public class Word {
    public enum Orientation {HORIZONTAL, VERTICAL}

    private final Character[] word;
    private final Board board;
    private final int length;
    private final Coordinate begin;
    private final Coordinate end;
    private final Orientation orientation;
    private boolean validWord = false;
    private final ArrayList<WordGraphNode> nodePointers = new ArrayList<>();

    // Constructor
    public Word(Board board, Character[] word, Coordinate begin, Coordinate end) {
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
        return charToWord.toString();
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

        boolean cpt = board.checkPlayableTiles(this);
        boolean b = board.legalMove(this);

//      System.out.println("DEBUG Word.setValidWord:" + bAndCpt + " : " + board);
        validWord = b && cpt;
//      if (!validWord) board.getWordGraph().containsInvalidWord();
        if (validWord) board.setPlayableTiles(this);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        var that = (Word) obj;

        return Objects.equals(this.begin, that.begin) &&
                Objects.equals(this.end, that.end);
    }

    @Override
    public int hashCode() {
        return Objects.hash(begin, end);
    }

    protected void addNodePointer(WordGraphNode node) {
        this.nodePointers.add(node);
    }
}
