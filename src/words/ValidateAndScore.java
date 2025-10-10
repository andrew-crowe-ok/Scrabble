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
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class ValidateAndScore {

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

//        Scanner scanner = new Scanner(System.in);
//        String line;
//        String file = scanner.nextLine();
        dict = new DictionaryLoader(args[0]);

        ValidateAndScore myProgram = new ValidateAndScore();
//        loadDictionary();
        myProgram.start();
    }

    /**
     * Starts program loop
     * @throws IOException for reading input file
     */
    public void start() throws IOException {
//        Scanner scanner = new Scanner(System.in);
        Board testInputBoard;
        Board originalBoard;
        Board resultBoard;

        String line;

        try (BufferedReader br
                     = new BufferedReader(new InputStreamReader(System.in))) {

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
//                          "\nDEBUG>>     TEST: " + testInputBoard
//                        + "\n      | ORIGINAL: " + originalBoard
//                        + "\n      |   RESULT: " + resultBoard);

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

                for (int x = 1; x <= origDimension; x++) {
                    for (int y = 1; y <= origDimension; y++) {

                        Pair<Integer, Integer> xy = new Pair<>(x,y);
                        BoardTile origTile = originalBoard.boardTileAt
                                (originalBoard.getCoordinate(xy));
                        BoardTile resultTile = resultBoard.boardTileAt
                                (resultBoard.getCoordinate(xy));

                        if (!origTile.isEmptyTile() &&
                                !resultTile.isEmptyTile()) {
                            resultTile.setWordMult(1);
                            resultTile.setLetterMult(1);
                        }
                    }
                }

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
                        = difference == null;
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
                            + issue + coordStr);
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
//        animalDict = new DictionaryLoader("animals.txt");
        dict = new DictionaryLoader("dictionary.txt");
//        enableDict = new DictionaryLoader("enable.txt");
//        sowpodsDict = new DictionaryLoader("sowpods.txt");
//        twl06Dict = new DictionaryLoader("twl06.txt");
    }

    private ArrayList<BoardTile> getNewTiles
            (Board originalBoard, Board resultBoard, int dimension) {

        ArrayList<BoardTile> newTiles = new ArrayList<>();

        // ITERATES THROUGH THE BOARD, ONE BOARDTILE AT A TIME, FROM TOP LEFT
        // CORNER, LEFT TO RIGHT, ROW BY ROW. USES BOARDTILE EMPTY BOOLEAN TO
        // COMPARE AND IDENTIFY THE TILES THAT ARE DIFFERENT BETWEEN BOARDS
        for (int y = 1; y <= dimension; y++) {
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
            System.out.println("\noriginal board:");
            originalBoard = false;
        } else {
            System.out.println("result board:");
            originalBoard = true;
        }

        board.printBoard();
        board.setAllAdjacents();
        board.linkTilesToGraphNodes();
    }

    public List<String> readConfig(int dimension) throws IOException {

        BoardLoader loader = new BoardLoader();
        List<String> fileArray;

        if (dimension == 7) {
            fileArray = loader.loadBoardTemplate(BLANK_BOARD_7_PATH);
        }
        else if (dimension == 21) {
            fileArray = loader.loadBoardTemplate(BLANK_BOARD_21_PATH);
        }
        else {
           fileArray = loader.loadBoardTemplate(BLANK_BOARD_15_PATH);
        }

        return fileArray;
    }

    public void copyBoardLetters(Board copyTo, Board copyFrom, int dimension) {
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
//        originalBoard.legalMove(lettersPlayed);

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

        if (lettersPlayed.isValidWord() || (
            !lettersPlayed.isValidWord() &&
            resultBoard.checkPlayableTiles(lettersPlayed) &&
            resultBoard.contiguous(lettersPlayed) &&
            !dict.validWord(lettersPlayed))) {

            System.out.println("play is legal");


            resultBoard.linkTilesToGraphNodes();
            int score
                    = calculateScore(originalBoard, resultBoard, lettersPlayed);


            System.out.println("score is " + score);
//            System.out.println("\nDEBUG>> " + "aW size " +
//                    + originalBoard.getAllWords().size());
//            System.out.println("\nDEBUG>> original words: " + originalBoard.getAllWords().size());
//            originalBoard.printAllWords(originalBoard.getAllWords());
//            System.out.println("\n      | " + "aW size " +
//                     resultBoard.getAllValidWords().size());
//            System.out.println("        result words: " + resultBoard.getAllWords().size());
//            resultBoard.printAllWords(resultBoard.getAllWords());
        }
        else {
            System.out.println("play is not legal");
        }
//        System.out.println();
    }

    private int calculateScore
            (Board origBoard, Board resultBoard, Word lettersPlayed) {

        int score = 0;
        if (lettersPlayed.getLength() > 6) score = 50;

        ArrayList<BoardTile> scoringTiles = new ArrayList<>();
        ArrayList<BoardTile> newTiles = new ArrayList<>();

        ArrayList<Word> newWords = new ArrayList<>();
        ArrayList<Word> origWords = origBoard.getAllWords();
        ArrayList<Word> resultWords = resultBoard.getAllValidWords();

        ArrayList<Word> wordsToDouble = new ArrayList<>();
        ArrayList<Word> wordsToTriple = new ArrayList<>();
        ArrayList<BoardTile> lettersToDouble = new ArrayList<>();
        ArrayList<BoardTile> lettersToTriple = new ArrayList<>();

//        for (Word word : origWords) {
//            if (!resultWords.contains(word)) {
//                resultWords.add(word);
//            }
//        }


        // Identifying all words that should be scored
        for (Word word : resultBoard.getAllWords()) {
//System.out.println("DEBUG>> original board contains " + word.getString() + ": " + origWords.contains(word));
            if (!origWords.contains(word)) newWords.add(word);
        }
       //resultBoard.getWordGraph().removePartialWords(resultBoard.getAllWords());
//System.out.println("DEBUG>> ");
//resultBoard.printAllWords(resultBoard.getAllWords());

        // Identifying all tiles that should be scored
//        for (Word word : newWords) {
//
//            ArrayList<WordGraphNode> nodes = word.getNodePointers();
//
//            for (WordGraphNode node : nodes) {
//                BoardTile tile = node.getBoardTile();
//                if (!scoringTiles.contains(tile)) scoringTiles.add(tile);
//            }
//        }

        // Identifying the new BoardTiles
        for (WordGraphNode node : lettersPlayed.getNodePointers()) {
            newTiles.add(node.getBoardTile());
//            scoringTiles.remove(node.getBoardTile());
        }


//System.out.println("DEBUG>>|");
//
//System.out.println("       | lettersPlayed " +
//        lettersPlayed.getNodePointers().getFirst().getBoardTile().getBoard() + " " +
//        lettersPlayed.getNodePointers().getFirst().getGraph() +
//        "\n       | newTiles " +
//        newTiles.getFirst().getBoard() + " " +
//        newTiles.getFirst().getBoard().getWordGraph());

//System.out.println("       | lettersPlayed nodePointer(2): " + lettersPlayed.getNodePointers().get(2));

        Set<Word> newSet = new HashSet<>(newWords);

        // Identifying multipliers
        for (BoardTile tile : newTiles) {

//System.out.println("       | Accessing " + tile.getWordGraphNode() + " at " + tile.getCoordinate());
/*
            if (tile.getLetterMult() == 2) {
                lettersToDouble.add(tile);
            }
            else if (tile.getLetterMult() == 3) lettersToTriple.add(tile);

 */
            if (tile.getWordMult() == 2) {
                wordsToDouble.addAll(tile.getWordGraphNode().getPartOfWords());
            }
            else if (tile.getWordMult() == 3) {
                wordsToTriple.addAll(tile.getWordGraphNode().getPartOfWords());
            }
        }

        // Calculating score
        for (Word word : newSet) {

            int wordScore = 0;

//System.out.println("DEBUG>> " + word.getString());

            for (WordGraphNode node : word.getNodePointers()) {
//System.out.println("        char " + node.getLetter() + " LM:" + node.getBoardTile().getLetterMult() + " WM:" + node.getBoardTile().getWordMult());
                BoardTile tile = node.getBoardTile();

                wordScore += (tile.getScoreValue() * tile.getLetterMult());
//System.out.println("        wordScore: " + wordScore);
//System.out.println("        score: " + score);

                tile.setLetterMult(1);
                tile.setWordMult(1);
            }

            if (wordsToDouble.contains(word) && wordsToTriple.contains(word)) {
                score += (wordScore * 6);
//                System.out.println("        cond1");
//                System.out.println("        score: " + score);
            }
            else if (wordsToDouble.contains(word)) {
                score += (wordScore * 2);
//                System.out.println("        cond2");
//                System.out.println("        score: " + score);
            }
            else if (wordsToTriple.contains(word)) {
                score += (wordScore * 3);
//                System.out.println("        cond3");
//                System.out.println("        score: " + score);
            }
            else {
                score += wordScore;
//                System.out.println("        cond4");
//                System.out.println("        score: " + score);
            }
        }
        return score;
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

    private static class BoardLoader {

        public List<String> loadBoardTemplate(String path) throws IOException {

            InputStream inputStream
                    = BoardLoader.class.getResourceAsStream(path);

            if (inputStream == null) {
                throw new IOException("error:  " + path );
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(
                    inputStream, StandardCharsets.UTF_8))) {
                return br.lines().collect(Collectors.toList());
            }
        }
    }
}
