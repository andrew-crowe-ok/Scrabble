import java.util.Arrays;

public class Word {
    public enum Orientation {HORIZONTAL, VERTICAL}

    private final Character[] word;
    private final int length;
    private final Coordinate begin;
    private final Coordinate end;
    private final Orientation orientation;

    Word(Character[] word, Coordinate begin, Coordinate end) {
        length = word.length;
        this.word = word;
        this.begin = begin;
        this.end = end;

        if (begin.y() == end.y()) {
            this.orientation = Orientation.HORIZONTAL;
        } else {
            this.orientation = Orientation.VERTICAL;
        }
    }

    public String getString() {
        return Arrays.toString(word);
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

    // connectedWords[]
    // scoreVal

}
