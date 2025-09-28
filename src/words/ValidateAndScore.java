/**
 * Andrew Crowe
 * 9/27/2025
 *
 * This is the main control loop of the program
 * for validating and scoring plays.
 */

package words;

import boards.*;
import dictionary.*;
import javafx.util.Pair;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class ValidateAndScore {

    public static DictionaryLoader animalDict;
    public static DictionaryLoader dict;
    public static DictionaryLoader enableDict;
    public static DictionaryLoader sowpodsDict;
    public static DictionaryLoader twl06Dict;

    private final static Path blank7 = Path.of("blankBoard7.txt");
    private final static Path blank15 = Path.of("blankBoard15.txt");
    private final static Path blank21 = Path.of("blankBoard21.txt");
    private final static Path blankWWF = Path.of("blankBoardWWF.txt");

    private boolean originalBoard = true;

    /**
     * Entry point
     * @param args args
     * @throws IOException for reading input files
     */
    public static void main(String[] args) throws IOException {

        ValidateAndScore myProgram = new ValidateAndScore();
        loadDictionary();
        myProgram.start();
    }

    /**
     * Starts program loop
     * @throws IOException for reading input file
     */
    public void start() throws IOException {
        Scanner scanner = new Scanner(System.in);
        Board testInputBoard;
        Board originalBoard;
        Board resultBoard;

///////////// MUST BE CHANGED TO ACCEPT TESTS FROM STANDARD INPUT \\\\\\\\\\\\\\
        String line;
        String file = scanner.nextLine();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            while ((line = br.readLine()) != null) {

                // FOR SKIPPING BLANK LINES IN EXAMPLE INPUT FILES
                if (line.isBlank()) continue;

                // INSTANTIATE ORIGINAL BOARD, SCAN FOR WORDS
                // BOARDS INSTANTIATE BOARDTILES AND WORDGRAPH
                int origDimension = Integer.parseInt(line);
                originalBoard =
                        new Board(readConfig(origDimension), origDimension);
                testInputBoard = new Board(br, origDimension);
                copyBoardLetters(originalBoard, testInputBoard, origDimension);
                boardSetup(originalBoard);

                line = br.readLine();

                // INSTANTIATE RESULT BOARD, SCAN FOR WORDS
                // BOARDS INSTANTIATE BOARDTILES AND WORDGRAPH
                int resultDimension = Integer.parseInt(line);
                resultBoard =
                        new Board(readConfig(resultDimension), resultDimension);
                testInputBoard = new Board(br, resultDimension);
                copyBoardLetters(resultBoard, testInputBoard, resultDimension);
                boardSetup(resultBoard);

//                System.out.println(
//                        "DEBUG TEST INPUT: " + testInputBoard
//                        + "\nDEBUG ORIGINAL: " + originalBoard
//                        + "\nDEBUG RESULT: " + resultBoard);

                // If board sizes do not match
                if (origDimension != resultDimension) {
                    System.out.println("Incompatible boards: sizes differ\n");
                    continue;
                }

                // Word lettersPlayed Contains the letters that were played,
                // regardless of whether they independently form a valid word.
                ArrayList<BoardTile> lettersPlayed = getNewTiles(originalBoard,
                        resultBoard, origDimension);

                BoardTile difference = compareBoards(originalBoard,resultBoard);

                // IF NOTHING WAS PLAYED:
                if (lettersPlayed == null && difference == null) {
                    System.out.println("play is empty");
                    System.out.println("play is not legal");
                    System.out.println();
                    continue;
                }

                // HELPER VARIABLES FOR DETERMINING IF BOARDS MATCH
                Pair<Integer, Integer> xy = new Pair<> (
                        difference.getCoordinate().x(),
                        difference.getCoordinate().y());

                Coordinate origCoord = originalBoard.getCoordinate(xy);
                Coordinate resultCoord = resultBoard.getCoordinate(xy);

                BoardTile origTile = originalBoard.boardTileAt(origCoord);
                BoardTile resultTile = resultBoard.boardTileAt(resultCoord);

                boolean boardsMatch
                        = compareBoards(originalBoard,resultBoard) == null;
                boolean multMatch =
                        origTile.getLetterMult() == resultTile.getLetterMult()
                        && origTile.getWordMult() == resultTile.getWordMult();
                boolean tileDeleted
                        = resultTile.isEmptyTile() &&
                        !origTile.isEmptyTile();

                // IF THE BOARDS DON'T MATCH
                if ((!boardsMatch && tileDeleted)
                        || (!boardsMatch && !multMatch)) {

                    int adjustedX = (origDimension - origCoord.y());
                    int adjustedY = (origCoord.x() - 1);
                    String coordStr = "(" + adjustedX + ", " + adjustedY + ")";

                    // IDENTIFY WHY THEY DON'T MATCH
                    String issue = getIssueString(origTile, resultTile);

                    System.out.println("Incompatible boards: "
                            + issue + coordStr + "\n");
                }
                else {
                    outputResults(originalBoard, resultBoard, lettersPlayed);
                }
            }
        } catch (IOException e) {
            throw new IOException(e);
        }
    }

    /**
     * Looks for any differences between boards aside from letters.
     * @param origBoard the original board
     * @param resultBoard the result board
     * @return the BoardTile that doesn't match
     */
    public BoardTile compareBoards(Board origBoard, Board resultBoard) {

        for (int y = 1; y <= origBoard.getDimension(); y++) {
            for (int x = 1; x <= origBoard.getDimension(); x++) {

                Pair<Integer,Integer> xy = new Pair<>(x,y);

                Coordinate origCoord = origBoard.getCoordinate(xy);
                Coordinate resultCoord = resultBoard.getCoordinate(xy);

                BoardTile origTile =
                        origBoard.boardTileAt(origCoord);
                BoardTile resultTile =
                        resultBoard.boardTileAt(resultCoord);

                // BOARDTILE COMPARISON
                if (!Objects.equals(origTile,resultTile)) {
                    return resultBoard.boardTileAt(resultCoord);
                }

            }
        }
        return null;
    }

    /**
     * Loads game dictionaries
     */
    public static void loadDictionary() {
        animalDict = new DictionaryLoader("animals.txt");
        dict = new DictionaryLoader("dictionary.txt");
        enableDict = new DictionaryLoader("enable.txt");
        sowpodsDict = new DictionaryLoader("sowpods.txt");
        twl06Dict = new DictionaryLoader("twl06.txt");
    }

    private ArrayList<BoardTile> getNewTiles
            (Board originalBoard, Board resultBoard, int dimension) {

        ArrayList<BoardTile> newTiles = new ArrayList<>();

        // ITERATES THROUGH THE BOARD, ONE BOARDTILE AT A TIME, FROM TOP LEFT
        // CORNER, LEFT TO RIGHT, ROW BY ROW. USES BOARDTILE EMPTY BOOLEAN TO
        // COMPARE AND IDENTIFY THE TILES THAT ARE DIFFERENT BETWEEN BOARDS
        for (int y = 7; y >= 1; y--) {
            for (int x = 1; x <= dimension; x++) {

                Coordinate currentCoord = originalBoard.getCoordinate
                        (new Pair<>(x, y));
                boolean firstTileEmpty =
                        originalBoard.boardTileAt(currentCoord).isEmptyTile();
                boolean secondTileEmpty =
                        resultBoard.boardTileAt(currentCoord).isEmptyTile();

                // BOARDTILE COMPARISON
                if (firstTileEmpty && !secondTileEmpty) {
                    BoardTile tile = resultBoard.boardTileAt(currentCoord);
                    newTiles.add(tile);
                    //node.notNew();
                }
            }
        }


        if (newTiles.isEmpty()) return null;

        // IF THE WORD IS VERTICAL, REVERSE THE LIST ORDER
        if (newTiles.getFirst().getCoordinate().x() ==
                newTiles.getLast().getCoordinate().x()) {
            Collections.reverse(newTiles);
        }
        return newTiles;
    }

    private void boardSetup(Board board) {

        board.updateBoard();

        if (originalBoard) {
            System.out.println("original board:");
            originalBoard = false;
        }
        else {
            System.out.println("result board:");
            originalBoard = true;
        }

        board.printBoard();
        board.setAllAdjacents();
        board.linkTilesToGraphNodes();
    }

    private List<String> readConfig(int dimension) {

        List<String> fileArray = new ArrayList<>();

        if (dimension == 7) {
            try (BufferedReader br = Files.newBufferedReader(blank7)) {
                fileArray = br.lines().toList();
            } catch (IOException e) {
                System.out.println("Blank board 7 read error");
            }
        }
        else if (dimension == 21) {
            try (BufferedReader br = Files.newBufferedReader(blank21)) {
                fileArray = br.lines().toList();
            } catch (IOException e) {
                System.out.println("Blank board 21 read error");
            }
        }
        else {
            try (BufferedReader br = Files.newBufferedReader(blank15)) {
                fileArray = br.lines().toList();
            } catch (IOException e) {
                System.out.println("Blank board 15 read error");
            }
        }

        return fileArray;
    }

    private void copyBoardLetters(Board copyTo, Board copyFrom, int dimension) {
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {

                Pair<Integer, Integer> xy = new Pair<>(i + 1, j + 1);

                Coordinate toCoord = copyTo.getCoordinate(xy);
                Coordinate fromCoord = copyFrom.getCoordinate(xy);

                BoardTile toTile = copyTo.boardTileAt(toCoord);
                BoardTile fromTile = copyFrom.boardTileAt(fromCoord);

                if (!fromTile.isEmptyTile()) {
                    toTile.setCharacter(fromTile.getLetter());
                }

                if (fromTile.isEmptyTile()
                        && (fromTile.getLetterMult() != toTile.getLetterMult()
                        || fromTile.getWordMult() != toTile.getWordMult()))
                {
                    toTile.setLetterMult(fromTile.getLetterMult());
                    toTile.setWordMult(fromTile.getWordMult());
                }
            }
        }
    }

    private void outputResults
            (Board originalBoard, Board resultBoard,
             ArrayList<BoardTile> lettersTiles)
    {


        Word lettersPlayed = boardTilesToWord(lettersTiles);
        resultBoard.getWordGraph().insert(lettersTiles, lettersPlayed);

//      System.out.println("DEBUG VAS.outputResults " + lettersPlayed.getString());

        StringBuilder output = new StringBuilder("play is ");

        lettersPlayed.setValidWord();
        originalBoard.legalMove(lettersPlayed);

        // OUTPUT THE NEW WORD
        for (int i = 0; i < lettersPlayed.getLength(); i++) {
            String coordinate;
            Character letter = lettersPlayed.getCharArray()[i];
            Coordinate thisCoord = lettersPlayed.getNodePointers()
                    .get(i).getCoordinate();

            int adjustedX = (originalBoard.getDimension() - thisCoord.y());
            int adjustedY = (thisCoord.x() - 1);

            if (i == lettersPlayed.getLength() - 1) {
                coordinate = "(" + adjustedX + ", "
                        + adjustedY + ") ";
            }
            else {
                coordinate = "(" + adjustedX + ", "
                        + adjustedY + "), ";
            }

            output.append(letter).append(" at ").append(coordinate);
        }

        //System.out.println(bool);
        System.out.println(output);

        if (lettersPlayed.isValidWord()) {
            System.out.println("play is legal");
//          calculate score
            System.out.println("score is null");
        }
        else {
            System.out.println("play is not legal");
        }
        System.out.println();
    }

    private String getIssueString(BoardTile origTile, BoardTile resultTile) {
        String issue = "";

        // IF A LETTER DOESN'T MATCH
        if (origTile.getLetter() != resultTile.getLetter()
                && resultTile.isEmptyTile()) {
            issue = "tile removed at ";
        }
        // ELSE IF A MULTIPLIER DOESN'T MATCH
        else if (origTile.getLetterMult() != resultTile.getLetterMult()
                || origTile.getWordMult() != resultTile.getWordMult())
        {
            issue = "multiplier mismatch at ";
        }

        return issue;
    }

    private Word boardTilesToWord(ArrayList<BoardTile> tiles) {
        Character[] letters = new Character[tiles.size()];
        for (int i = 0; i < letters.length; i++) {
            letters[i] = tiles.get(i).getLetter();
        }

        return new Word(tiles.getFirst().getBoard(), letters,
            tiles.getFirst().getCoordinate(), tiles.getLast().getCoordinate());
    }

    @SuppressWarnings("unused")
    private void testBoardRead() {
        String boardConfig;
        Scanner scanner = new Scanner(System.in);

        //boardConfig = scanner.nextLine();
        boardConfig = "testBoard.txt";

        try {
            BufferedReader br = new BufferedReader(new FileReader(boardConfig));
            Board board = new Board(br);
            board.printBoard();
        } catch (IOException e) {
            System.out.println("file not found");
        }
    }

    @SuppressWarnings("unused")
    private Board blankBoard(int dimension) throws IOException {

        String boardConfig = String.format("blankBoard%d.txt", dimension);

        BufferedReader br = new BufferedReader(new FileReader(boardConfig));
        return new Board(br, dimension);
    }
}
