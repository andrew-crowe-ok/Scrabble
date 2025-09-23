import java.util.ArrayList;
import java.util.Objects;

public class Word {
    public enum Orientation {HORIZONTAL, VERTICAL}

    private final Character[] word;
    private final int length;
    private final Coordinate begin;
    private final Coordinate end;
    private final Orientation orientation;
    private final boolean validWord;
    private final ArrayList<WordGraphNode> nodePointers = new ArrayList<>();

    Word(Board board, Character[] word, Coordinate begin, Coordinate end) {
        length = word.length;
        this.word = word;
        this.begin = begin;
        this.end = end;

        if (begin.y() == end.y()) {
            this.orientation = Orientation.HORIZONTAL;
        } else {
            this.orientation = Orientation.VERTICAL;
        }

        validWord = board.validateWord(this.getString());
//        System.out.println(Board.validateWord(this.getString()));
//        System.out.println(Board.validateWord(this));
        if (!validWord) board.getWordGraph().containsInvalidWord();
    }

    public void addNodePointer(WordGraphNode node) {
        this.nodePointers.add(node);
    }

    public ArrayList<WordGraphNode> getNodePointers() {
        return nodePointers;
    }

    public String getString() {
        StringBuilder charToWord = new StringBuilder();
        for (int i = 0; i < length; i++) {
            charToWord.append(word[i]);
        }
        return charToWord.toString();
    }

    public Character[] getCharArray() {
        return word;
    }

    public int getLength() {
        return length;
    }

    public Coordinate getBegin() {
        return begin;
    }

    public Coordinate getEnd() {
        return end;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public boolean isValidWord() {
        return validWord;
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
    // connectedWords[]
    // scoreVal

}
