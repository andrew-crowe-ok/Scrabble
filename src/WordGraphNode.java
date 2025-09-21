import javafx.util.Pair;

import java.util.ArrayList;

public class WordGraphNode {

    private boolean endOfWord;
    private boolean startOfWord;
    private Character letter;
    private final BoardTile boardTile;
    private final Coordinate vertex;

    // Adjacents
    private WordGraphNode upAdj = null;
    private WordGraphNode rightAdj = null;
    private WordGraphNode downAdj = null;
    private WordGraphNode leftAdj = null;
    private ArrayList<Word> partOfWords;

    public WordGraphNode(Coordinate vertex) {
        this.vertex = vertex;
        this.boardTile = Board.boardTileAt(vertex);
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
            upAdj = WordGraph.getNodeAt(upCoord);
        }
        if (WordGraph.hasNodeAt(rightCoord)) {
            rightAdj = WordGraph.getNodeAt(rightCoord);
        }
        if (WordGraph.hasNodeAt(downCoord)) {
            downAdj = WordGraph.getNodeAt(downCoord);
        }
        if (WordGraph.hasNodeAt(leftCoord)) {
            leftAdj = WordGraph.getNodeAt(leftCoord);
        }
    }

    public WordGraphNode[] getAdjacents() {
        return new WordGraphNode[] {upAdj, rightAdj, downAdj, leftAdj};
    }

    public void setEndOfWord() {
        endOfWord = true;
    }

    public void setStartOfWord() {
        startOfWord = true;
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
}
