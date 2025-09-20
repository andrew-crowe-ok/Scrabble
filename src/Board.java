import java.io.BufferedReader;
import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;

public class Board {

    private static final Map<Coordinate, BoardTile>
            boardTileMap = new HashMap<>();
    private final List<ArrayList<BoardTile>> boardRows;
    private final WordGraph wordGraph;
    private final BoardTile center;
    private static int dimension = 0;

    Board(BufferedReader br) throws IOException {

        dimension = Integer.parseInt(br.readLine());
        boardRows = new ArrayList<>();
        int count = 0;
        String line;

        for (int i = 1; i <= dimension; i++) {

            line = br.readLine();
            String[] tiles = line.split(" +");
            ArrayList<BoardTile> row = new ArrayList<>();

            // creates each tile in a row, based on configuration file
            for (int j = 1; j <= dimension; j++) {

                int wordMult = 1;
                int letterMult = 1;

                Coordinate position = new Coordinate
                        (j, (dimension - (i - 1)), dimension);
                String t = tiles[j - 1];


                if (Pattern.matches("\\d\\W", t)) {
                    wordMult = Character.getNumericValue(t.charAt(0));
                } else if (Pattern.matches("\\W\\d", t)) {
                    letterMult = Character.getNumericValue(t.charAt(1));
                }

                BoardTile node =
                    new BoardTile(wordMult, letterMult, position);
                boardTileMap.put(position, node);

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

        center = boardRows.get(dimension /2).get(dimension /2);
        center.setPlayableTile();
        wordGraph = new WordGraph(center);
    }

    private BoardTile getCenter() {
        return center;
    }

    public WordGraph getWordGraph() {
        return wordGraph;
    }

    public static int getDimension() {
        return dimension;
    }

    public static BoardTile boardTileAt(Coordinate coordinate) {
        return boardTileMap.get(coordinate);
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
}
