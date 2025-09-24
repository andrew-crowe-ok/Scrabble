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

    public static void main(String[] args) throws IOException {
        //testBoardRead();
        loadDictionary();
        //validateWords();



        // BEGINNING OF PROGRAM
        ValidateAndScore myProgram = new ValidateAndScore();
        myProgram.validateWords();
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
//                System.out.print(" " + fromTile.isEmptyTile() + " " +
//                        toTile.isEmptyTile() + " " + fromTile.getLetterMult() + " " +
//                        fromTile.getWordMult() + " " + toTile.getLetterMult() + " "
//                        + toTile.getWordMult() + "\n");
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

    public void validateWords() throws RuntimeException, IOException {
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
//                System.out.println();
//                originalBoard.printBoard();
//                System.out.println();
                testInputBoard = new Board(br, origDimension);
//                testInputBoard.printBoard();
//                System.out.println();
                copyBoardLetters(originalBoard, testInputBoard, origDimension);
                boardSetup(originalBoard);

                line = br.readLine();

                // INSTANTIATE RESULT BOARD, SCAN FOR WORDS
                // BOARDS INSTANTIATE BOARDTILES AND WORDGRAPH
                int resultDimension = Integer.parseInt(line);
                resultBoard =
                        new Board(readConfig(resultDimension), resultDimension);
//                resultBoard.printBoard();
//                System.out.println();
                testInputBoard = new Board(br, resultDimension);

//                System.out.println();
                copyBoardLetters(resultBoard, testInputBoard, resultDimension);
//                testInputBoard.printBoard();
                boardSetup(resultBoard);

                // HELPER VARIABLES FOR DETERMINING IF BOARDS MATCH


                // If board sizes do not match
                if (origDimension != resultDimension) {
                    System.out.println("Incompatible boards: sizes differ\n");
                    continue;
                }

                // Extract differences between boards and store them
                // before resetting result board.
                // Word lettersPlayed Contains the letters that were played,
                // regardless of whether they independently form a valid word.
                Word lettersPlayed = getNewTiles(originalBoard, resultBoard,
                        origDimension);
                ArrayList<Word> allNewWords = resultBoard.getAllWords();


                // Reset result board
                //resultBoard = originalBoard;

                // Add words back to result board. Tests word recognition
                // and placement capability as well as preserves multipliers
//                for (Word word : allNewWords) {
//                    resultBoard.getWordGraph().insert(word);
//              System.out.println(compareBoards(originalBoard,resultBoard) != null);
                // IF NOTHING WAS PLAYED

                BoardTile difference = compareBoards(originalBoard,resultBoard);

                if (lettersPlayed == null && difference == null) {
                    System.out.println("play is empty");
                    System.out.println("play is not legal");
                    System.out.println();
                    continue;
                }

//                Coordinate coord = compareBoards(originalBoard,resultBoard)
//                        .getCoordinate();


                Pair<Integer, Integer> xy = new Pair<> (
                        difference.getCoordinate().x(),
                        difference.getCoordinate().y());

                Coordinate origCoord = originalBoard.getCoordinate(xy);
                Coordinate resultCoord = resultBoard.getCoordinate(xy);

                BoardTile origTile = originalBoard.boardTileAt(origCoord);
                BoardTile resultTile = resultBoard.boardTileAt(resultCoord);

                boolean boardsMatch
                        = compareBoards(originalBoard,resultBoard) == null;
//System.out.println(boardsMatch);
                boolean multMatch =
                        origTile.getLetterMult() == resultTile.getLetterMult()
                                && origTile.getWordMult() == resultTile.getWordMult();
//System.out.println(multMatch);
                boolean tileDeleted
                        = resultTile.isEmptyTile() &&
                        !origTile.isEmptyTile();
//System.out.println(resultTile.isEmptyTile() + ", " + origTile.isEmptyTile());
                // IF THE BOARDS DON'T MATCH

//System.out.println("boards match = " + boardsMatch);
//System.out.println("tile deleted = " + tileDeleted);
//System.out.println("multipliers match = " + multMatch);
//System.out.println("boards do not match and tile deleted = " + (!boardsMatch && tileDeleted));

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
            throw new RuntimeException(e);
        }
    }

    private void outputResults
            (Board originalBoard, Board resultBoard, Word lettersPlayed)
    {
/*
        ArrayList<Word> words1 = originalBoard.getAllWords();
        ArrayList<Word> words2 = resultBoard.getAllWords();

        ArrayList<Word> allNewWords = new ArrayList<>();

        for (Word word : words2) {
            if (!words1.contains(word)) {
                allNewWords.add(word);
            }
        }
 */
        resultBoard.getWordGraph().insert(lettersPlayed);
//        System.out.println("NEW WORD: "
//                + lettersPlayed.getString());
        //}
        StringBuilder output = new StringBuilder("play is ");
        //resultBoard = originalBoard;


        // OUTPUT THE NEW WORD
        for (int i = 0; i < lettersPlayed.getLength(); i++) {
            String coordinate;
//                        WordGraphNode node
//                                = resultBoard.getWordGraph()
//                                .readGraph(lettersPlayed, i);
            Character letter = lettersPlayed.getCharArray()[i];
            Coordinate thisCoord = lettersPlayed.getNodePointers()
                    .get(i).getVertex();
//                        for (int j = 0; j < lettersPlayed.getNodePointers().size(); j++) {
//                            lettersPlayed.getNodePointers().get(j).getVertex().printCoordinate();
//                        }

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

//System.out.println(words1.size());
//System.out.println(words2.size());
        System.out.println(output);
//      System.out.println(lettersPlayed.isValidWord());
        if (lettersPlayed.isValidWord()) {
            System.out.println("play is legal");
//          calculate score
            System.out.println("score is null");
        }
        else {
            System.out.println("play is not legal");
        }
        System.out.println();
//                    Character[] testChar = new Character[] {'t', 'e', 's', 't'};
//                    Word testWord = new Word(testChar, lettersPlayed.getBegin(), lettersPlayed.getEnd());
//                    System.out.println(testWord.isValidWord());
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

    public BoardTile compareBoards(Board origBoard, Board resultBoard) {

        BoardTile difference = null;

        for (int y = 1; y <= origBoard.getDimension(); y++) {
            for (int x = 1; x <= origBoard.getDimension(); x++) {

                Pair<Integer,Integer> xy = new Pair<>(x,y);

                Coordinate origCoord = origBoard.getCoordinate(xy);
                Coordinate resultCoord = resultBoard.getCoordinate(xy);

                BoardTile origTile =
                        origBoard.boardTileAt(origCoord);
                BoardTile resultTile =
                        resultBoard.boardTileAt(resultCoord);

//                System.out.print(" " + origTile.getLetterMult() + origTile.getWordMult() + resultTile.getLetterMult() + resultTile.getWordMult() + "\n");

                // BOARDTILE COMPARISON
                if (!Objects.equals(origTile,resultTile)) {
                    return resultBoard.boardTileAt(resultCoord);
                }

            }
        }
        return null;
    }

    public void printWords(ArrayList<Word> words) {
        for (Word word : words) System.out.print(word.getString() + " ");
    }

    /**
     * Compares the two boards by starting from the
     * bottom-left tile (1, 1) and moving left to right
     * across each row. When a tile is found that exists on
     * resultBoard but not originalBoard, a List of words that
     * the tile/letter belongs to is obtained. Each word in
     * that list is then checked, tile by tile, for equality
     * between boards. When the only word that is composed
     * entirely of newly placed tiles is found, it is
     * placed into a Character array and returned.
     * @param originalBoard the original board
     * @param resultBoard the result board
     * @param dimension side length of board
     * @return the newly placed characters on the board
     */
    public Word getNewTiles
    (Board originalBoard, Board resultBoard, int dimension) {
//        originalBoard.updateBoard();
//        originalBoard.linkTilesToGraphNodes();
//        resultBoard.updateBoard();
//        resultBoard.linkTilesToGraphNodes();

        ArrayList<BoardTile> newTiles = new ArrayList<>();

        // ITERATES THROUGH THE BOARD, ONE BOARDTILE AT A TIME, FROM (1,1)
        // LEFT TO RIGHT, ROW BY ROW. USES BOARDTILE EMPTY BOOLEAN TO COMPARE
        // AND IDENTIFY THE TILES THAT ARE DIFFERENT BETWEEN BOARDS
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

                    // Get all words associated with this
                    // new tile via its WordGraph
//currentCoord.printCoordinate();
//System.out.println(resultBoard.boardTileAt(currentCoord).getWordGraphNode().toString());
                    // EACH WORDGRAPH NODE MAINTAINS A LIST OF EVERY WORD IT IS
                    // A PART OF. ONE OF THESE WORDS WILL BE THE ONE CREATED BY
                    // NEW TILES. THIS LINE OF CODE USES THE LINK BETWEEN BOARDTILE,
                    // BOARD, AND WORDGRAPH OBJECTS TO OBTAIN THE WORDGRAPH NODE
                    // ASSOCIATED WITH THIS TILE AND GET ITS LIST OF WORDS THAT
                    // IT IS PART OF.
/*
                    ArrayList<Word> containsNewWord =
                            resultBoard.boardTileAt(currentCoord)
                            .getWordGraphNode()
                            .getPartOfWords();

                    // check each word to find the one composed
                    // only of newly placed tiles
                    for (Word word : containsNewWord) {

                        boolean thisWord = true;

                        // Check every tile in the word
                        for (WordGraphNode node : word.getNodePointers()) {

                            Coordinate tileCoord = node.getVertex();

                            boolean oldTileEmpty = originalBoard.boardTileAt
                                        (tileCoord).isEmptyTile();

                            boolean newTileEmpty = resultBoard.boardTileAt
                                        (tileCoord).isEmptyTile();

                            if (!oldTileEmpty || newTileEmpty) {
                                thisWord = false;
                                break;
                            }
                        }

                        if (thisWord) {
                            return word;
                        }
                    }

 */
                }
            }
        }

        if (newTiles.isEmpty()) {
            return null;
        }
        // IF THE WORD IS VERTICAL, REVERSE THE LIST ORDER
        if (newTiles.getFirst().getCoordinate().x() ==
                newTiles.getLast().getCoordinate().x()) {
            Collections.reverse(newTiles);
        }
        Character[] newChars = new Character[newTiles.size()];
        for (int i = 0; i < newChars.length; i++) {
            newChars[i] = newTiles.get(i).getLetter();
        }
        return new Word(resultBoard, newChars,
                newTiles.getFirst().getCoordinate(),
                newTiles.getLast().getCoordinate());
        // When this function is called, it should be guaranteed to
        // find a word to return. Therefore, it should not reach this
        // IllegalStateException.
    }

    public void testBoardRead() {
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

    public static void loadDictionary() {
        animalDict = new DictionaryLoader("animals.txt");
        dict = new DictionaryLoader("dictionary.txt");
        enableDict = new DictionaryLoader("enable.txt");
        sowpodsDict = new DictionaryLoader("sowpods.txt");
        twl06Dict = new DictionaryLoader("twl06.txt");
    }

    public Board blankBoard(int dimension) throws IOException {

        String boardConfig = String.format("blankBoard%d.txt", dimension);

        BufferedReader br = new BufferedReader(new FileReader(boardConfig));
        return new Board(br, dimension);
    }
}
