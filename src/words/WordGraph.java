/**
 * Andrew Crowe
 * 9/27/2025
 *
 * This class maintains a graph of all words
 * that have been played on the board
 */

package words;

import boards.*;
import javafx.util.Pair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class WordGraph {

    private final Board board;
    private final WordGraphNode root;
    private boolean containsInvalidWord = false;
    private final ArrayList<Word> allWords = new ArrayList<>();
    private final ArrayList<Word> allValidWords = new ArrayList<>();
    private final Map<Coordinate, WordGraphNode>
            vertices = new HashMap<>();

    // Constructor
    public WordGraph(Board board, BoardTile center) {
        this.board = board;
        this.root = new WordGraphNode(board,this,center.getCoordinate());
    }

    // Copy constructor
    public WordGraph(WordGraph other, Board newBoard) {

        this.board = newBoard;
        this.containsInvalidWord = other.containsInvalidWord;

        for (Map.Entry<Coordinate, WordGraphNode>
                entry : other.vertices.entrySet())
        {
            Coordinate newCoord = newBoard.getCoordinate
                    (new Pair<>(entry.getKey().x(), entry.getKey().y()));

            this.vertices.put(newCoord, new WordGraphNode(entry.getValue(),
                    newBoard, this, newCoord));
        }

        this.root = this.vertices.get(newBoard.getCenter().getCoordinate());

        this.setAllAdjacents();
    }

    /**
     * Populates this graph's word lists from another WordGraph.
     * Used to deep copy word objects during graph cloning.
     * @param other The WordGraph to copy words from.
     */
    public void populateWordsFrom(WordGraph other) {
        for (Word word : other.allWords) {
            this.allWords.add(new Word(word, this.board));
        }

        for (Word word : other.allValidWords) {
            this.allValidWords.add(new Word(word, this.board));
        }
    }

    /**
     * Determines the beginning and ending Coordinates of each letter in
     * a Word and instantiates a WordGraphNode at each Coordinate.
     * Used for reading boards with pre-existing words on it.
     * @param word the Word to be added to the graph
     */
    public void insert(Word word) {

        Coordinate xy;
        Coordinate start = word.getBegin();
        WordGraphNode vertex;
        int x = start.x();
        int y = start.y();
        boolean vertical = (word.getOrientation() == Word.Orientation.VERTICAL);

        // Iterate through each character of the word, create a new
        // node in the WordGraph for each character if a node does
        // not already exist, and assign a Coordinate object to the node.
//System.out.println("DEBUG>>| BOARD " + board);
        for (int i = 0; i < word.getLength(); i ++) {

            // Determine orientation of word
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

            // If this node does not already exist,
            // generate a new node
            if (!vertices.containsKey(xy)) {
                vertex = new WordGraphNode(board, this, xy);

//System.out.println("       | Node added at " + vertex.getCoordinate());
                vertex.setLetter(word.getCharArray()[i]);
                vertex.setAdjacents(board, this);

                vertices.put(xy, vertex);
            }
            else {
                vertex = vertices.get(xy);
            }

            BoardTile tile = vertex.getBoardTile();

            if (tile.isEmptyTile()) {

                Character c = word.getCharArray()[i];

                vertex.setLetter(c);
                tile.setCharacter(Character.toLowerCase(c));
            }

            // Add this Word to the list of Words that
            // this WordGraphNode/character is associated with
            vertex.partOfWord(word);

            // Add this WordGraphNode to the list of nodes
            // associated with the Word being inserted
            word.addNodePointer(vertex);


            // Updates beginning/end of word flags
            // maintained by the WordGraphNodes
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

        // WordGraphNodes become aware of all adjacent nodes
        setAllAdjacents();
        word.setValidWord();

//        System.out.println("\nDEBUG>> "+ word.getString() +" valid: " + word.isValidWord() + "   board: " + board);
//        System.out.println("      | vDictW " + ValidateAndScore.sowpodsDict.validWord(word));
//        System.out.println("      | cPT " + board.checkPlayableTiles(word));

        // Since a Word object is required to generate new nodes in
        // the graph and to get correct output of letters played,
        // this code differentiates between valid and non-valid words.
        if (word.isValidWord()){
            allWords.add(word);
            allValidWords.add(word);
//            removePartialWords(allValidWords);
        }
        else if (ValidateAndScore.dict.validWord(word) &&
                !board.checkPlayableTiles(word)) {
            allWords.add(word);
        }
    }

    /**
     * An alternate insertion method that specifically
     * inserts newly played tiles to the graph.
     * @param tiles an ArrayList of newly played BoardTiles
     * @param word the Word object containing the new letters
     */
    public void insert(ArrayList<BoardTile> tiles, Word word) {

        Coordinate xy;
        WordGraphNode vertex;

        // Iterate through each character of the word, create a new
        // node in the WordGraph for each character if a node does
        // not already exist, and assign a Coordinate object to the node.
//System.out.println("DEBUG>>| BOARD " + board);
        for (int i = 0; i < tiles.size(); i ++) {
            BoardTile tile = tiles.get(i);
            xy = tile.getCoordinate();

            // If this node does not already exist,
            // generate a new node
            if (!vertices.containsKey(xy)) {
                vertex = new WordGraphNode(board, this, xy);
                vertex.setLetter(tile.getLetter());
//System.out.println("       | letter " + vertex.getLetter() + /*" and " + vertex +*/ " added to " + board + " " + this + " at " + vertex.getCoordinate());
                vertex.setAdjacents(board, this);
                vertices.put(xy, vertex);
            }
            else {
                vertex = vertices.get(xy);
            }

            // Add this Word to the list of Words that
            // this WordGraphNode/character is associated with
            vertex.partOfWord(word);

            // Add this WordGraphNode to the list of nodes
            // associated with the Word being inserted
            word.addNodePointer(vertex);


            // Updates beginning/end of word flags
            // maintained by the WordGraphNodes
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

        // WordGraphNodes become aware of all adjacent nodes
        setAllAdjacents();
        word.setValidWord();


//        System.out.println("\nDEBUG>> "+ word.getString() +" valid: " + word.isValidWord() + "   board: " + board);
//        System.out.println("      | vDictW " + ValidateAndScore.sowpodsDict.validWord(word));
//        System.out.println("      | cPT " + board.checkPlayableTiles(word));


        // Since a Word object is required to generate new nodes in
        // the graph and to get correct output of letters played,
        // this code differentiates between valid and non-valid words.
        if (word.isValidWord()){
            allWords.add(word);
            allValidWords.add(word);
//            removePartialWords(allValidWords);
        }
        else if (ValidateAndScore.dict.validWord(word) &&
                !board.checkPlayableTiles(word)) {
            allWords.add(word);
        }
    }

    /**
     * Determines if this graph contains the given Word
     * @param word a Word object
     * @return boolean
     */
    public boolean containsWord(Word word) {
        return allValidWords.contains(word);
    }

    /**
     * Finds all valid words inserted into this graph
     * @return an ArrayList of Word objects
     */
    public ArrayList<Word> getAllValidWords() {
        return allValidWords;
    }

    /**
     * Finds all words inserted into this graph.
     * @return an ArrayList of Word objects
     */
    public ArrayList<Word> getAllWords() {
        return allWords;
    }

    /**
     * Returns the root node for this graph
     * @return a WordGraphNode object
     */
    public WordGraphNode getRoot() {
        return root;
    }

    /**
     * Determines if a WordGraphNode exists at the given Coordinate
     * @param coordinate a Coordinate object
     * @return boolean
     */
    public boolean hasNodeAt(Coordinate coordinate) {
        return vertices.containsKey(coordinate);
    }

    /**
     * Returns the WordGraphNode at a given Coordinate
     * @param coordinate a Coordinate object
     * @return WordGraphNode object
     */
    public WordGraphNode getNodeAt(Coordinate coordinate) {
        if (hasNodeAt(coordinate)) {
            return vertices.get(coordinate);
        }
        return null;
    }

    /**
     * Removes words from a list that are partial segments of other, longer words.
     * @param validWords The list of words to process.
     */
    public void removePartialWords(ArrayList<Word> validWords) {

        Iterator<Word> word = validWords.iterator();
        while (word.hasNext()) {
            Word partialWord = word.next();
//System.out.println("DEBUG>> check for removal " + partialWord.getString());
//System.out.println("DEBUG>> potential partialWord: " + partialWord.getString() + ": " + partialWord(partialWord, validWords));
            if (partialWord(partialWord, validWords)) {
                word.remove();

            }
        }
    }

    private boolean partialWord
            (Word partialWord, ArrayList<Word> validWords) {

        ArrayList<WordGraphNode> partialNodes = partialWord.getNodePointers();
        WordGraphNode start = partialNodes.getFirst();
        WordGraphNode end = partialNodes.getLast();

        for (Word validWord : validWords) {
//System.out.println("DEBUG>> " + partialWord.getString() + " == " + validWord.getString() + " : " + (partialWord == validWord) );
            ArrayList<WordGraphNode> validNodes = validWord.getNodePointers();

            if (  !( partialWord == validWord ) &&
                   ( validNodes.contains(start) &&
                     validNodes.contains(end) )
            ) {

                return true;
//                if (validWord.getLength() > word.getLength()) {

//                }
            }
        }
        return false;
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

    @SuppressWarnings("unused")
    private WordGraphNode readGraph(Word word, int i) {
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

    @SuppressWarnings("unused")
    private void containsInvalidWord() {
        containsInvalidWord = true;
    }

    @SuppressWarnings("unused")
    private boolean getContainsInvalidWord() {
        return containsInvalidWord;
    }
}
