import javafx.util.Pair;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;

public class Board {

    private static final Map<Coordinate, BoardTile>
            boardTileMap = new HashMap<>();
    private static final Map<Pair<Integer, Integer>, Coordinate>
            coordinates = new HashMap<>();
    private final List<ArrayList<BoardTile>> boardRows;
    private final WordGraph wordGraph;
    private final BoardTile centerTile;
    private static int dimension = 0;

    Board(BufferedReader br) throws IOException {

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
                    new BoardTile(wordMult, letterMult, coordinate);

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

        int center = (dimension/2) + 1;
        centerTile = boardTileAt(getCoordinate(new Pair<>(center,center)));
        centerTile.setPlayableTile();
        wordGraph = new WordGraph(centerTile);
    }

    Board(BufferedReader br, int val) throws IOException {

        dimension = val;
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
                Pair<Integer, Integer> xy = new Pair<>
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
                        new BoardTile(wordMult, letterMult, coordinate);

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

        int center = (dimension/2) + 1;
        centerTile = boardTileAt(getCoordinate(new Pair<>(center,center)));
        centerTile.setPlayableTile();
        wordGraph = new WordGraph(centerTile);
        setAllAdjacents();
        //updateBoard();
    }

    public void updateBoard() {
        findVertWords();
        findHorizWords();
    }

    public static int getDimension() {
        return dimension;
    }

    public static boolean validateWord(Word word) {
        return  TEST.dict.validWord(word) ||
                TEST.animalDict.validWord(word) ||
                TEST.enableDict.validWord(word) ||
                TEST.sowpodsDict.validWord(word) ||
                TEST.twl06Dict.validWord(word);
    }

    public static boolean validateWord(String word) {
        return  TEST.dict.validWord(word) ||
                TEST.animalDict.validWord(word) ||
                TEST.enableDict.validWord(word) ||
                TEST.sowpodsDict.validWord(word) ||
                TEST.twl06Dict.validWord(word);
    }

    public static BoardTile boardTileAt(Coordinate coordinate) {
        return boardTileMap.get(coordinate);
    }

    public static Coordinate getCoordinate(Pair<Integer,Integer> xy) {
        return coordinates.get(xy);
    }

    public ArrayList<Word> getAllWords() {
        return wordGraph.getAllWords();
    }

    public void printBoard() {
        for (ArrayList<BoardTile> row : boardRows) {
            for (BoardTile tile : row) {
                //tile.printCoordinate();
                tile.printTile();
            }
            System.out.print("\n");
        }
    }

    public void printTest() {
        int count = 0;
        for (ArrayList<BoardTile> row : boardRows) {
            count++;
        }
        System.out.print(count);
    }

    private void findVertWords() {
//System.out.println("finding vertical");
        for (int x = 1; x <= dimension; x++) {

            int y = dimension;

            while (y >= 1) {

                BoardTile position
                        = boardTileAt(getCoordinate(new Pair<>(x,y)));

                if (position != null && !position.isEmptyTile()) {
                    Word word = constructWord(position, true);
//System.out.println(word.getString());
//position.getCoordinate().printCoordinate();
                    y = word.getEnd().y() - 1;
                }
                else {
                    y--;
                }
            }
        }
    }

    private void findHorizWords() {
//System.out.println("finding horizontal");
        for (int y = dimension; y >= 1; y--) {

            int x = 1;

            while (x <= dimension) {

                BoardTile position
                        = boardTileAt(getCoordinate(new Pair<>(x, y)));

                if (position != null && !position.isEmptyTile()) {
                    Word word = constructWord(position, false);
//System.out.println(word.getString());
//position.getCoordinate().printCoordinate();
                    x = word.getEnd().x() + 1;
                }
                else {
                    x++;
                }
            }
        }
    }

    private Word constructWord(BoardTile position, boolean vertical) {
        ArrayList<Character> letters = new ArrayList<>();
        Coordinate startCoord = position.getCoordinate();
        Coordinate endCoord = position.getCoordinate();// = position.getCoordinate();

        while (!position.isEmptyTile()) {
//position.printCoordinate();

            letters.add(position.getLetter());
            endCoord = position.getCoordinate();
            if (updateNext(position, vertical) != null) {
                position = updateNext(position, vertical);
//position.getCoordinate().printCoordinate();
            }
            else {
                break;
            }
        }
//System.out.println(letters.size());
        Word word = new Word(letters.toArray
                (new Character[0]), startCoord, endCoord);
        if (letters.size() >= 2 &&
//            TEST.dict.validWord(word) &&
            !wordGraph.containsWord(word)) {
            wordGraph.insert(word);
        }
        return word;
    }

    private BoardTile updateNext(BoardTile position, boolean vertical) {
        BoardTile next;
//System.out.println(vertical);
//position.down().getCoordinate().printCoordinate();
        if (vertical) {
            next = position.down();
        }
        else {
            next = position.right();
        }

        return next;
    }

    private void setAllAdjacents() {
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {
                Pair<Integer,Integer> xy = new Pair<>(i + 1, j +1);
                boardTileAt(getCoordinate(xy)).setAdjacents();
            }
        }
    }

    private BoardTile getCenter() {
        return centerTile;
    }

    public WordGraph getWordGraph() {
        return wordGraph;
    }
}
