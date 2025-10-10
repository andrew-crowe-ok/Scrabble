package words;

import boards.*;
import dictionary.*;
import javafx.util.Pair;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class WordSolver {

    public static DictionaryLoader dict;
//    public static DictionaryLoader animalDict;
//    public static DictionaryLoader enableDict;
//    public static DictionaryLoader sowpodsDict;
//    public static DictionaryLoader twl06Dict;

    private static final String BLANK_BOARD_7_PATH = "/blankBoard7.txt";
    private static final String BLANK_BOARD_15_PATH = "/blankBoard15.txt";
    private static final String BLANK_BOARD_21_PATH = "/blankBoard21.txt";
    private static final String BLANK_BOARD_WWF_PATH = "/blankBoardWWF.txt";

    private boolean originalBoard = true;

    /**
     * Entry point
     * @param args args
     * @throws IOException for reading input files
     */
    public static void main(String[] args) throws IOException {

        dict = new DictionaryLoader(args[0]);

        WordSolver solver = new WordSolver();

        solver.start();
    }

    /**
     * Starts program loop
     * @throws IOException for reading input file
     */
    public void start() throws IOException {

        ValidateAndScore helper = new ValidateAndScore();

        Board testInputBoard;
        Board originalBoard;
        Board resultBoard;

        String line;

        try (BufferedReader br
                     = new BufferedReader(new InputStreamReader(System.in))) {

            while ((line = br.readLine()) != null) {

                // For skipping blank lines in the input file
                if (line.isBlank()) continue;

                // Instantiates original Board, scans for words
                int origDimension = Integer.parseInt(line);
                originalBoard =
                    new Board(helper.readConfig(origDimension), origDimension);

                testInputBoard = new Board(br, origDimension);
                helper.copyBoardLetters
                        (originalBoard, testInputBoard, origDimension);

                boardSetup(originalBoard);

                // Reads computer tray from input,
                // parses to an ArrayList of Characters
                line = br.readLine();
                String[] temp = line.split("");
                ArrayList<Character> tray = new ArrayList<>();
                for (String letter : temp) {
                    tray.add(letter.toCharArray()[0]);
                }

                findBestMove(originalBoard, tray);

//                // Instantiates result Board, scans for words
//                int resultDimension = Integer.parseInt(line);
//
//                resultBoard =
//                    new Board
//                        (helper.readConfig(resultDimension), resultDimension);
//
//                testInputBoard = new Board(br, resultDimension);
//
//                helper.copyBoardLetters
//                        (resultBoard, testInputBoard, resultDimension);
//
//                boardSetup(resultBoard);
            }
        }
    }

    private void findBestMove(Board board, ArrayList<Character> tray) {

        ArrayList<BoardTile> anchorTiles = getAnchorTiles(board);
        ArrayList<Character[]> crossCheckSets = getCrossCheckSets(anchorTiles);


    }

    private ArrayList<Character[]> getCrossCheckSets(ArrayList<BoardTile> ts) {


        for (BoardTile t : ts) {

        }
    }

    private ArrayList<BoardTile> getAnchorTiles(Board board) {

        ArrayList<BoardTile> anchors = new ArrayList<>();

        for (int i = 1; i <= board.getDimension(); i++) {
            for (int j = 1; j <= board.getDimension(); j++) {

                Pair<Integer,Integer> xy = new Pair<>(i, j);
                BoardTile tile = board.boardTileAt(board.getCoordinate(xy));

                if (           tile.isEmptyTile() &&
                   (   tile.up().isPlayableTile() ||
                    tile.right().isPlayableTile() ||
                     tile.down().isPlayableTile() ||
                     tile.left().isPlayableTile()))
                {
                    anchors.add(tile);
                }
            }
        }
        return anchors;
    }

    private void boardSetup(Board board) {

        board.updateBoard();

        if (originalBoard) {
            System.out.println("\nInput board:");
            originalBoard = false;
        } else {
            System.out.println("Solution board:");
            originalBoard = true;
        }

        board.printBoard();
        board.setAllAdjacents();
        board.linkTilesToGraphNodes();
    }
}
