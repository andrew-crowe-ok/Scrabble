/**
 * Andrew Crowe
 * 9/27/2025
 *
 * This class creates and maintains the game board. It contains a variety
 * of methods that update the board and the status of its tiles.
 */

package boards;

import javafx.util.Pair;
import words.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;

public class Board {

    private Map<Coordinate, BoardTile>
            boardTileMap = new HashMap<>();
    private Map<Pair<Integer, Integer>, Coordinate>
            coordinates = new HashMap<>();
    private List<ArrayList<BoardTile>> boardRows;
    private WordGraph wordGraph;
    private BoardTile centerTile;
    private int dimension;


    // Constructor
    public Board(BufferedReader br) throws IOException {

        dimension = Integer.parseInt(br.readLine());
        boardRows = new ArrayList<>();
        String line;

        for (int i = 1; i <= dimension; i++) {

            line = br.readLine();
            String[] tiles = line.split(" +");
            ArrayList<BoardTile> row = new ArrayList<>();

            // creates each tile in a row, based on configuration file
            for (int j = 1; j <= dimension; j++) {

                int wordMult = 1;
                int letterMult = 1;
                Pair<Integer,Integer> xy = new Pair<>
                        (j, (dimension - (i - 1)));

                Coordinate coordinate = new Coordinate
                        (xy.getKey(), xy.getValue(), dimension);
                String t = tiles[j - 1];


                if (Pattern.matches("\\d\\W", t)) {
                    wordMult = Character.getNumericValue(t.charAt(0));
                } else if (Pattern.matches("\\W\\d", t)) {
                    letterMult = Character.getNumericValue(t.charAt(1));
                }

                BoardTile node =
                    new BoardTile(this, wordMult, letterMult, coordinate);

                boardTileMap.put(coordinate, node);
                coordinates.put(xy, coordinate);

                if (Pattern.matches("\\w", t)) {
                    node.setCharacter(t.charAt(0));
                }

                //node.printCoordinate();
                //node.printTile();

                // adds node to row
                row.add(node);
            }

            // adds completed row to the board
            boardRows.add(row);

            //System.out.println();
        }
//System.out.println("BOARDTILES CREATED");
        int center = (dimension/2) + 1;
        centerTile = boardTileAt(getCoordinate(new Pair<>(center,center)));
        centerTile.setPlayableTile();
//System.out.println("GRAPH CREATED");
        wordGraph = new WordGraph(this, centerTile);
        setAllAdjacents();
        linkTilesToGraphNodes();
        updateBoard();
    }

    // Constructor
    public Board(List<String> br, int val) throws IOException {

        dimension = val;
        boardRows = new ArrayList<>();
        String line;

        for (int i = 1; i <= dimension; i++) {

            // READING BOARDCONFIG FROM STRING
            line = br.get(i - 1);
//          System.out.println(line);
            String[] lineOfTiles = line.split(" +");

            // Next several lines of code solve an issue
            // where characters were read into the wrong
            // boardTiles if a character existed on the
            // left edge of the board.
            ArrayList<String> tempTiles
                    = new ArrayList<>(Arrays.asList(lineOfTiles));

            if (tempTiles.size() > dimension) {
                tempTiles.removeFirst();
            }

            String[] tiles = new String[tempTiles.size()];
            for (int k = 0; k < tempTiles.size(); k++) {
                tiles[k] = tempTiles.get(k);
            }

            ArrayList<BoardTile> row = new ArrayList<>();

            // ITERATES BUFFER ROW BY ROW
            for (int j = 1; j <= dimension; j++) {

                int wordMult = 1;
                int letterMult = 1;
                Pair<Integer, Integer> xy = new Pair<>
                        (j, (dimension - (i - 1)));

                // CREATES A COORDINATE FROM A PAIR OBJECT.
                // USING A PAIR OBJECT AS A KEY FOR THE
                // COORDINATE HASH MAP ENSURES THAT A SINGULAR
                // COORDINATE OBJECT CAN ALWAYS BE ACCESSED
                // WITHOUT PASSING THE OBJECT ITSELF AROUND.
                Coordinate coordinate = new Coordinate
                        (xy.getKey(), xy.getValue(), dimension);
                String t = tiles[j - 1];

                // USES PATTERN MATCHING TO READ TILES IN BOARD
                // CONFIG FILE AND IDENTIFY THEIR CONTENTS
                if (Pattern.matches("\\d\\W", t)) {
                    wordMult = Character.getNumericValue(t.charAt(0));
                } else if (Pattern.matches("\\W\\d", t)) {
                    letterMult = Character.getNumericValue(t.charAt(1));
                }

                // INSTANTIATING BOARDTILES
                BoardTile node =
                        new BoardTile(this, wordMult,
                                letterMult, coordinate);

                if (Pattern.matches("[a-zA-Z]", t) && t.length() == 1) {
                    char letter = t.charAt(0);

                    if (Character.isUpperCase(letter)) {
                        node.setBlank(true);
                    }
                    node.setCharacter(letter);
                }

                // ADD BOARDTILE TO HASH MAP THAT USES COORDINATE OBJECT AS A KEY
                boardTileMap.put(coordinate, node);
                // ADD COORDINATE OBJECT TO A HASHMAP THAT USES A PAIR<INT, INT>
                // OBJECT AS THE KEY. PAIRS WITH THE SAME INT VALUES ARE EQUAL
                // AND HASH AS SUCH. THEREFORE, THE COORDINATE OBJECT CAN
                // ALWAYS BE ACCESSED FROM ANYWHERE THE PROGRAM USES
                // INTEGERS TO REPRESENT X AND Y COORDINATES. THE COORDINATE
                // OBJECT CAN THEN BE USED TO ACCESS OTHER NECESSARY OBJECTS
                coordinates.put(xy, coordinate);

                row.add(node);
            }

            boardRows.add(row);
        }

        // DETERMINES CENTER TILE OF BOARD AND SETS IT TO PLAYABLE
        int center = (dimension/2) + 1;
        centerTile = boardTileAt(getCoordinate(new Pair<>(center,center)));
        centerTile.setPlayableTile();

        // INSTANTIATES THE WORDGRAPH TO TRACK PLAYED WORDS
        wordGraph = new WordGraph(this, centerTile);

        // MAKES ALL BOARDTILES AWARE OF THEIR ADJACENT TILES
        setAllAdjacents();

        // CREATES ACCESS BETWEEN BOARDTILE AND WORDGRAPHNODE
        // OBJECTS THAT SHARE THE SAME COORDINATE
        linkTilesToGraphNodes();

        // READS IN ALL THE WORDS ON THE BOARD. NOTE THAT THE BOARD INIT
        // ABOVE ONLY IDENTIFIES CHARACTERS - NOT WORDS - AND BINDS THEM
        // TO BOARDTILES.
        // UPDATEBOARD SCANS THE BOARD VERTICALLY AND HORIZONTALLY, READING
        // EVERY WORD IT FINDS INTO A WORD OBJECT THAT IS THEN INSERTED INTO
        // THE WORDGRAPH. THE WORDGRAPH TRACKS WORDS PLAYED AND ASSIGNS
        // COORDINATE OBJECTS TO EACH CHARACTER OF THE WORD.
        updateBoard();
    }

    // Constructor
    public Board(BufferedReader br, int val) throws IOException {

        dimension = val;
        boardRows = new ArrayList<>();
        String line;

        for (int i = 1; i <= dimension; i++) {
//      System.out.println("i=["+i+"]");

            // READING BOARDCONFIG FILE FROM BUFFER
            line = br.readLine();
//          System.out.println(line);
            String[] lineOfTiles = line.split(" +");

            // Next several lines of code solve an issue
            // where characters were read into the wrong
            // boardTiles if a character existed on the
            // left edge of the board.
            ArrayList<String> tempTiles
                    = new ArrayList<>(Arrays.asList(lineOfTiles));

            if (tempTiles.size() > dimension) {
                tempTiles.removeFirst();
            }

            String[] tiles = new String[tempTiles.size()];
            for (int k = 0; k < tempTiles.size(); k++) {
                tiles[k] = tempTiles.get(k);
            }


//          System.out.println("ROW: " + Arrays.toString(tiles) + " " + tiles.length);
            ArrayList<BoardTile> row = new ArrayList<>();
//          System.out.println("DIM " + dimension);
            // ITERATES BUFFER ROW BY ROW
            for (int j = 1; j <= dimension; j++) {
//                System.out.println("int j=["+j+"]");

                int wordMult = 1;
                int letterMult = 1;
                Pair<Integer, Integer> xy = new Pair<>
                        (j, (dimension - (i - 1)));

                // CREATES A COORDINATE FROM A PAIR OBJECT.
                // USING A PAIR OBJECT AS A KEY FOR THE
                // COORDINATE HASH MAP ENSURES THAT A SINGULAR
                // COORDINATE OBJECT CAN ALWAYS BE ACCESSED
                // WITHOUT PASSING THE OBJECT ITSELF AROUND.
                Coordinate coordinate = new Coordinate
                        (xy.getKey(), xy.getValue(), dimension);
                String t = tiles[j - 1];
//              System.out.println("str t=[" + t + "]");

                // USES PATTERN MATCHING TO READ TILES IN BOARD
                // CONFIG FILE AND IDENTIFY THEIR CONTENTS
                if (Pattern.matches("\\d\\W", t)) {
                    wordMult = Character.getNumericValue(t.charAt(0));
                } else if (Pattern.matches("\\W\\d", t)) {
                    letterMult = Character.getNumericValue(t.charAt(1));
                }

                // INSTANTIATING BOARDTILES
                BoardTile node =
                        new BoardTile(this, wordMult,
                                letterMult, coordinate);

                if (Pattern.matches("[a-zA-Z]", t) && t.length() == 1) {
                    char letter = t.charAt(0);

                    if (Character.isUpperCase(letter)) {
                        node.setBlank(true);
                    }
                    node.setCharacter(letter);
                }

                // ADD BOARDTILE TO HASH MAP THAT USES COORDINATE OBJECT AS A KEY
                boardTileMap.put(coordinate, node);
                // ADD COORDINATE OBJECT TO A HASHMAP THAT USES A PAIR<INT, INT>
                // OBJECT AS THE KEY. PAIRS WITH THE SAME INT VALUES ARE EQUAL
                // AND HASH AS SUCH. THEREFORE, THE COORDINATE OBJECT CAN
                // ALWAYS BE ACCESSED FROM ANYWHERE THE PROGRAM USES
                // INTEGERS TO REPRESENT X AND Y COORDINATES. THE COORDINATE
                // OBJECT CAN THEN BE USED TO ACCESS OTHER NECESSARY OBJECTS
                coordinates.put(xy, coordinate);

                //node.printCoordinate();
                //node.printTile();

                // ADDS EACH NODE TO THE LIST/ROW IT IS ON
                row.add(node);
            }

            // ADDS EACH ROW OF LENGTH DIMENSION TO THE BOARD
            boardRows.add(row);

//          System.out.println();
        }

        // DETERMINES CENTER TILE OF BOARD AND SETS IT TO PLAYABLE
        int center = (dimension/2) + 1;
        centerTile = boardTileAt(getCoordinate(new Pair<>(center,center)));
        centerTile.setPlayableTile();

        // INSTANTIATES THE WORDGRAPH TO TRACK PLAYED WORDS
        wordGraph = new WordGraph(this, centerTile);

        // MAKES ALL BOARDTILES AWARE OF THEIR ADJACENT TILES
        setAllAdjacents();

        // CREATES ACCESS BETWEEN BOARDTILE AND WORDGRAPHNODE
        // OBJECTS THAT SHARE THE SAME COORDINATE
        linkTilesToGraphNodes();

        // READS IN ALL THE WORDS ON THE BOARD. NOTE THAT THE BOARD INIT
        // ABOVE ONLY IDENTIFIES CHARACTERS - NOT WORDS - AND BINDS THEM
        // TO BOARDTILES.
        // UPDATEBOARD SCANS THE BOARD VERTICALLY AND HORIZONTALLY, READING
        // EVERY WORD IT FINDS INTO A WORD OBJECT THAT IS THEN INSERTED INTO
        // THE WORDGRAPH. THE WORDGRAPH TRACKS WORDS PLAYED AND ASSIGNS
        // COORDINATE OBJECTS TO EACH CHARACTER OF THE WORD.
        updateBoard();
    }

    // Copy constructor
    public Board(Board other) {

        this.dimension = other.dimension;
        this.coordinates = new HashMap<>();
        this.boardTileMap = new HashMap<>();
        this.boardRows = new ArrayList<>();

        for (Map.Entry<Pair<Integer, Integer>, Coordinate>
                entry : other.coordinates.entrySet())
        {
            this.coordinates.put(entry.getKey(),
                    new Coordinate(entry.getValue()));
        }

        for (int i = 0; i < other.boardRows.size(); i++) {
            ArrayList<BoardTile> row = other.boardRows.get(i);
            ArrayList<BoardTile> newRow = new ArrayList<>();

            for (BoardTile tile : row) {

                Coordinate newCoord
                    = this.getCoordinate(new Pair<>
                        (tile.getCoordinate().x(), tile.getCoordinate().y()));

                BoardTile newTile
                        = new BoardTile(tile, this, newCoord);

                this.boardTileMap.put(newCoord, newTile);
                newRow.add(newTile);
            }
            this.boardRows.add(newRow);
        }

        int centerXY = (dimension / 2) + 1;
        this.centerTile
                = this.boardTileAt(this.getCoordinate(new Pair<>
                    (centerXY, centerXY)));

        this.setAllAdjacents();
        this.wordGraph = new WordGraph(other.wordGraph, this);
        this.wordGraph.populateWordsFrom(other.wordGraph);
        this.linkTilesToGraphNodes();
    }

    /**
     * Reads in all the words on the board. Note that the board init
     * only identifies existing characters and binds them to BoardTiels.
     * updateBoard() scans the board vertically and horizontally, reading
     * every word it finds into a Word object that is then inserted into
     * the WordGraph.
     */
    public void updateBoard() {
        findVertWords();
        findHorizWords();
    }

    /**
     * @return side length of board
     */
    public int getDimension() {
        return dimension;
    }

    /**
     * Makes sure that a Word is played adjacent to existing tiles
     * @param word the word to be played
     * @return boolean
     */
    public boolean checkPlayableTiles(Word word) {
        ArrayList<WordGraphNode> nodes = word.getNodePointers();
//        System.out.println("DEBUG Board.checkPlayableTiles:" +
//            word.getCharArray().length + " getNodePointers:" + nodes.size()
//            + " : " + this);
        if (centerTile.isEmptyTile() &&
            !nodes.contains(centerTile.getWordGraphNode())) {
            return false;
        }

        for (WordGraphNode node : nodes) {
            BoardTile tile = node.getBoardTile();
            String coord = tile.getCoordinate().toString();
//            System.out.println("DEBUG>> NODE:"+coord+"CHAR: "+tile.getLetter());

            if (tile.isPlayableTile()) {
                return true;
            }
            if (tile.up() != null) {
                if (tile.up().isPlayableTile()) {
                    return true;
                }
            }
            if (tile.right() != null) {
                if (tile.right().isPlayableTile()) {
                    return true;
                }
            }
            if (tile.down() != null) {
                if (tile.down().isPlayableTile()) {
                    return true;
                }
            }
            if (tile.left() != null) {
                if (tile.left().isPlayableTile()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Iterates through the tiles of a newly played
     * word and updates their isPlayableTile flag
     * @param word newly played Word
     */
    public void setPlayableTiles(Word word) {
//        System.out.println("DEBUG:: Board.setPlayableTiles : " + this);
        ArrayList<WordGraphNode> nodes = word.getNodePointers();

        for (WordGraphNode node : nodes) {
                BoardTile tile = node.getBoardTile();
                tile.setPlayableTile();
        }
    }

    /**
     * Ensures that the word to be played meets
     * all conditions for a legal move.
     * @param word the Word to be played
     * @return boolean
     */
    public boolean legalMove(Word word) {

        boolean cpt = checkPlayableTiles(word);
        boolean vw = ValidateAndScore.dict.validWord(word);
        boolean contiguous = contiguous(word);

        // boolean iet = !centerTile.isEmptyTile();

//        System.out.println("DEBUG Board.validateWord : " + this);
//        System.out.println("\n      " + word.getString() + ": cPT: "
//                + cpt);
//        System.out.println("      " + word.getString() + ": vDictW: "
//                + vw + "\n");

//        System.out.println("DEBUG>> " + word.getString() + " contiguous: " + contiguous);
        return cpt && vw && contiguous;
    }

    /**
     * Ensures that the letters played are all in the same
     * row or column and that no empty tiles exist between them
     * @param word Word object
     * @return boolean
     */
    public boolean contiguous(Word word) {
        ArrayList<WordGraphNode> nodes = word.getNodePointers();
        BoardTile tile = nodes.getFirst().getBoardTile();
        BoardTile endTile = nodes.getLast().getBoardTile();

//        System.out.println("DEBUG>> first, last :  " + word.getBegin().x()  + ", " + word.getEnd().x());
        if (word.getBegin().y() == word.getEnd().y()) {
            while (tile.right() != endTile && tile.right() != null) {
//                System.out.println("DEBUG>> rightTile " + tile.right().getLetter());
                if (tile.right().isEmptyTile()) {
                    return false;
                }
                tile = tile.right();
            }
            return true;
        }
        else if (word.getBegin().x() == word.getEnd().x()) {
            while (tile.down() != endTile && tile.down() != null) {
                if (tile.down().isEmptyTile()) {
                    return false;
                }
                tile = tile.down();
            }
            return true;
        }
        else {
            return false;
        }
    }

    /**
     * Obtains the boardTile object located at a given position
     * @param coordinate an object that stores location
     * @return boardTile at given coordinate
     */
    public BoardTile boardTileAt(Coordinate coordinate) {
        return boardTileMap.get(coordinate);
    }

    /**
     * Obtains a Coordinate object from literal integer coordinates
     * @param xy a Pair object composed of the literal integer coordinates
     * @return a Coordinate object
     */
    public Coordinate getCoordinate(Pair<Integer, Integer> xy) {
        return coordinates.get(xy);
    }

    /**
     * Accesses all valid words stored in the WordGraph
     * @return a List of Word objects
     */
    public ArrayList<Word> getAllValidWords() {
        return wordGraph.getAllValidWords();
    }

    /**
     * Access all words stored in the WordGraph
     * @return a List of Word objects
     */
    public ArrayList<Word> getAllWords() {
        return wordGraph.getAllWords();
    }

    /**
     * Displays board in console
     */
    public void printBoard() {
        for (ArrayList<BoardTile> row : boardRows) {
            for (BoardTile tile : row) {
                //tile.printCoordinate();
                tile.printTile();
            }
            System.out.print("\n");
        }
    }

    /**
     * Iterates through the board and sets each BoardTile's adjacent BoardTiles
     */
    public void setAllAdjacents() {
        for (int i = 1; i <= dimension; i++) {
            for (int j = 1; j <= dimension; j++) {

                Pair<Integer,Integer> xy = new Pair<>(i, j);

                boardTileAt(getCoordinate(xy)).setAdjacents();
            }
        }
    }

    /**
     * Iterates through the board by BoardTile and
     * calls each tile's setWordGraph method.
     * Establishes a connection between BoardTile and
     * WordGraphNode objects that share the same
     * Coordinate object.
     */
    public void linkTilesToGraphNodes() {
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {

                Pair<Integer, Integer> xy = new Pair<>(i + 1, j + 1);
                Coordinate thisCoord = getCoordinate(xy);

                if (wordGraph.hasNodeAt(thisCoord)) {
                    boardTileAt(thisCoord).setWordGraph();
                    boardTileAt(thisCoord).linkWordGraphNode();
                    //boardTileAt(thisCoord).getCoordinate().printCoordinate();
                    boardTileAt(thisCoord).setWordGraph();
                }
            }
        }
    }

    /**
     * @return the WordGraph for this board
     */
    public WordGraph getWordGraph() {
        return wordGraph;
    }

    /**
     * Returns this board's center BoardTile
     * @return BoardTile object
     */
    public BoardTile getCenter() {
        return centerTile;
    }

    /**
     * Prints all words in the provided array
     * @param allWords ArrayList of Word objects
     */
    public void printAllWords(ArrayList<Word> allWords) {

        if (allWords.isEmpty()) {
            System.out.println("        EMPTY");
            return;
        }

        for (Word word : allWords) {
            String wordString = word.getString();
            System.out.println("        " + wordString);
        }
    }

    /**
     * Scans board for valid words in vertical orientation
     */
    private void findVertWords() {

        for (int x = 1; x <= dimension; x++) {

            int y = dimension;

            while (y >= 1) {

                BoardTile position
                        = boardTileAt(getCoordinate(new Pair<>(x,y)));

                if (position != null && !position.isEmptyTile()) {
                    Word word = constructWord(position, true);

                    y = word.getEnd().y() - 1;
                }
                else {
                    y--;
                }
            }
        }
    }

    /**
     * Scans board for valid words in horizontal orientation
     */
    private void findHorizWords() {

        for (int y = dimension; y >= 1; y--) {

            int x = 1;

            while (x <= dimension) {

                BoardTile position
                        = boardTileAt(getCoordinate(new Pair<>(x, y)));

                if (position != null && !position.isEmptyTile()) {
                    Word word = constructWord(position, false);

                    x = word.getEnd().x() + 1;
                }
                else {
                    x++;
                }
            }
        }
    }

    /**
     * Iterates through BoardTiles to read their characters into a Word object.
     * @param position the starting Coordinate of the word
     * @param vertical a flag that determines which direction to read the word
     * @return a completed Word object
     */
    private Word constructWord(BoardTile position, boolean vertical) {
        ArrayList<Character> letters = new ArrayList<>();
        Coordinate startCoord = position.getCoordinate();
        Coordinate endCoord = position.getCoordinate();

        while (!position.isEmptyTile()) {

            letters.add(position.getLetter());
            endCoord = position.getCoordinate();

            if (updateNext(position, vertical) != null) {
                position = updateNext(position, vertical);
            }
            else {
                break;
            }
        }

        // INSTANTIATES WORD OBJECT
        // VALIDWORD REQUIREMENT CAN BE TOGGLED HERE
        Word word = new Word(this, letters.toArray
                (new Character[0]), startCoord, endCoord);

        if (letters.size() >= 2 &&
            !wordGraph.containsWord(word)) {
            wordGraph.insert(word);
//            word.setValidWord();
        }

        return word;
    }

    private BoardTile updateNext(BoardTile position, boolean vertical) {
        BoardTile next;

        if (vertical) {
            next = position.down();
        }
        else {
            next = position.right();
        }

        return next;
    }
}
