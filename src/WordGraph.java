import javafx.util.Pair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class WordGraph {

    private final Board board;
    private final WordGraphNode root;
    private boolean containsInvalidWord = false;
    private final ArrayList<Word> allWords = new ArrayList<>();
    private final Map<Coordinate, WordGraphNode>
            vertices = new HashMap<>();

    WordGraph(Board board, BoardTile center) {
        this.board = board;
        this.root = new WordGraphNode(board,this,center.getCoordinate());
    }

    /**
     * Determines the beginning and ending Coordinates of each letter in
     * a Word and instantiates a WordGraphNode at each Coordinate.
     * @param word the Word to be added to the graph
     */
    public void insert(Word word) {
System.out.println(word.getString().toUpperCase());
        Coordinate xy;
        Coordinate start = word.getBegin();
        WordGraphNode vertex;
        int x = start.x();
        int y = start.y();
        boolean vertical = (word.getOrientation() == Word.Orientation.VERTICAL);

        for (int i = 0; i < word.getLength(); i ++) {

            if (vertical) {
                Pair<Integer, Integer> vertCoord =
                        new Pair<>(x, y - i);
                xy = board.getCoordinate(vertCoord);
            }
            else {
                Pair<Integer,Integer> horizCoord =
                        new Pair<>(x + i, y);
                xy = board.getCoordinate(horizCoord);
            }

            if (!vertices.containsKey(xy)) {
                vertex = new WordGraphNode(board, this, xy);
//System.out.println("NODE CREATED");
//System.out.println(xy);
//vertex.getVertex().printCoordinate();
                vertex.setLetter(word.getCharArray()[i]);
                vertex.setAdjacents(board, this);
                vertices.put(xy, vertex);
            }
            else {
                vertex = vertices.get(xy);
            }

            vertex.partOfWord(word);
            word.addNodePointer(vertex);


            if (i == 0 && !vertex.isStartOfWord()) {
                vertex.toggleStartOfWord();
            }
            else if (i == word.getLength() && !vertex.isEndOfWord()) {
                vertex.toggleEndOfWord();
            }
            else {
                if (vertex.isStartOfWord()) {
                    vertex.toggleStartOfWord();
                }
                if (vertex.isEndOfWord()) {
                    vertex.toggleEndOfWord();
                }
            }
        }
        setAllAdjacents();
        //System.out.println(word.getNodePointers().size());
//System.out.println(allWords.size());
//System.out.println(word.getString());
        allWords.add(word);
//System.out.println(allWords.size());
    }

    public WordGraphNode readGraph(Word word, int i) {
        System.out.println("readGraph");

        if (word.getOrientation() == Word.Orientation.VERTICAL) {
            return getNodeAt(board.getCoordinate(
                    new Pair<>(word.getBegin().x(), word.getBegin().y() - i)));
        }
        else {
            return getNodeAt(board.getCoordinate(
                    new Pair<>(word.getBegin().x() + i, word.getBegin().y())));
        }
    }

    public boolean containsWord(Word word) {
        return allWords.contains(word);
    }

    public void containsInvalidWord() {
        containsInvalidWord = true;
    }

    public boolean getContainsInvalidWord() {
        return containsInvalidWord;
    }

    public ArrayList<Word> getAllWords() {
        return allWords;
    }

    public WordGraphNode getRoot() {
        return root;
    }

    public boolean hasNodeAt(Coordinate coordinate) {
        return vertices.containsKey(coordinate);
    }

    public WordGraphNode getNodeAt(Coordinate coordinate) {
        return vertices.get(coordinate);
    }

    /**
     * Iterates through the WordGraph by iterating through the board
     * and checking if a WordGraphNode exists at the given Coordinate.
     * If it exists, it finds its adjacent WordGraphNodes.
     */
    private void setAllAdjacents() {
        for (int i = 0; i < board.getDimension(); i++) {
            for (int j = 0; j < board.getDimension(); j++) {

                Pair<Integer,Integer> xy = new Pair<>(i + 1, j + 1);

                if (this.hasNodeAt(board.getCoordinate(xy))) {
                    this.getNodeAt(board.getCoordinate(xy))
                            .setAdjacents(board, this);
                }
            }
        }
    }
}
