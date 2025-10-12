package words;

import boards.*;
import dictionary.*;
import javafx.util.Pair;

import java.io.*;
import java.util.*;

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
    private static ValidateAndScore helper = new ValidateAndScore();

    /**
     * Entry point
     * @param args args
     * @throws IOException for reading input files
     */
    public static void main(String[] args) throws IOException {

        dict = new DictionaryLoader("sowpods.txt");
//        dict = new DictionaryLoader(args[0]);

        WordSolver solver = new WordSolver();

        ValidateAndScore.dict = dict;

        solver.start();
    }

    /**
     * Starts program loop
     * @throws IOException for reading input file
     */
    public void start() throws IOException {

        Board testInputBoard;
        Board originalBoard;
        Board resultBoard;

        String line;

        try (BufferedReader br
                     = new BufferedReader(new InputStreamReader(System.in))) {

            while ((line = br.readLine()) != null) {

                // For skipping blank lines in the input file
                if (line.isBlank()) continue;

                int dimension = Integer.parseInt(line);

                // Instantiates original Board, scans for words
                originalBoard =
                    new Board(helper.readConfig(dimension), dimension);

                testInputBoard = new Board(br, dimension);
                helper.copyBoardLetters
                        (originalBoard, testInputBoard, dimension);

                boardSetup(originalBoard);

                // Reads computer tray from input,
                // parses to an ArrayList of Characters
                line = br.readLine();
                String[] temp = line.split("");
                ArrayList<Character> tray = new ArrayList<>();
                for (String letter : temp) {
                    tray.add(letter.toUpperCase().toCharArray()[0]);
                }

                // Instantiates result board that will be used to make
                // board comparisons that determine the score of a
                // given play
                resultBoard =
                        new Board(helper.readConfig(dimension), dimension);

                helper.copyBoardLetters
                        (resultBoard, originalBoard, dimension);

                boardSetup(resultBoard);

                System.out.println("\nInput board:");
                originalBoard.printBoard();

//                String trayString = tray.toString();
                System.out.println("Tray: " + line);

                findBestMove(originalBoard, resultBoard, tray);

                System.out.println();
            }
        }
    }

    private void findBestMove
    (Board origBoard, Board resultBoard, ArrayList<Character> tray)
    {

        ArrayList<BoardTile> anchorTiles = getAnchorTiles(resultBoard);

        HashMap<BoardTile, Set<Character>> vertCrossCheckSets
                = getVertCrossCheckSets(anchorTiles);
        HashMap<BoardTile, Set<Character>> horizCrossCheckSets
                = getHorizCrossCheckSets(anchorTiles);

        Word highestVertScoreWord = generateVertMoves
                (origBoard, resultBoard, tray,
                        anchorTiles, horizCrossCheckSets);
//        System.out.println("DEBUG>> " + highestVertScoreWord.getString());
        int highestVertScore = highestVertScoreWord.getScoreVal();

        Word highestHorizScoreWord = generateHorizMoves
                (origBoard, resultBoard, tray,
                        anchorTiles, vertCrossCheckSets);
        int highestHorizScore = highestHorizScoreWord.getScoreVal();

        resultBoard = new Board(origBoard);

        if (highestVertScore > highestHorizScore) {
            outputResults(origBoard, resultBoard, highestVertScoreWord);
        }
        else {
            outputResults(origBoard, resultBoard, highestHorizScoreWord);
        }
    }

    private Word generateVertMoves
    (Board origBoard, Board resultBoard, ArrayList<Character> tray,
     ArrayList<BoardTile> ts, HashMap<BoardTile, Set<Character>> crschks)
    {
        ArrayList<Word> allValidMoves = new ArrayList<>();
        Word highestScoreWord = null;

        for (BoardTile anchor : ts) {

//            System.out.println("DEBUG>> " + anchor.getCoordinate().toString());

            String prefix;
            String suffix;

            if (anchor.up() != null && !anchor.up().isEmptyTile()) {

                StringBuilder prefixBuilder = new StringBuilder();
                BoardTile t = anchor.up();

                while (t != null && !t.isEmptyTile()) {
                    prefixBuilder.insert(0, t.getLetter());
                    t = t.up();
                }

                prefix = prefixBuilder.toString();
                TrieNode triePrefix = dict.findNode(prefix);

//                System.out.println("DEBUG>> VERTICAL PREFIX " + prefix);

                if (triePrefix != null) {
                    extendDown(prefix, triePrefix, anchor, tray,
                        crschks, allValidMoves, resultBoard, true);
                }

            }
            else {

                int limit = anchor.getDistanceToEdges()[0];

                findUpParts("", dict.getTrieRoot(), anchor, tray,
                        crschks, allValidMoves, resultBoard, limit);
            }
        }

//        System.out.println("DEBUG>> " + allValidMoves.size());

        for (Word word : allValidMoves) {

            resultBoard = new Board(origBoard);
            resultBoard.getWordGraph().insert(word);
            resultBoard.updateBoard();
            resultBoard.linkTilesToGraphNodes();

            int scoreVal = helper.calculateScore(origBoard, resultBoard, word);
//            System.out.println(word.getString() + " " + scoreVal);
            word.setScoreVal(scoreVal);

            if (highestScoreWord == null ||
                scoreVal > highestScoreWord.getScoreVal())
            {
                highestScoreWord = word;
            }
        }

//        System.out.println("DEBUG>> HIGHEST SCORE WORD: " + highestScoreWord.getString());
        return highestScoreWord;
    }

    private Word generateHorizMoves
    (Board origBoard, Board resultBoard, ArrayList<Character> tray,
     ArrayList<BoardTile> ts, HashMap<BoardTile, Set<Character>> crschks)
    {
        ArrayList<Word> allValidMoves = new ArrayList<>();
        Word highestScoreWord = null;

        for (BoardTile anchor : ts) {

            String prefix;
            String suffix;

            if (anchor.left() != null && !anchor.left().isEmptyTile()) {

                StringBuilder prefixBuilder = new StringBuilder();
                BoardTile t = anchor.left();

                while (t != null && !t.isEmptyTile()) {
                    prefixBuilder.insert(0, t.getLetter());
                    t = t.left();
                }

                prefix = prefixBuilder.toString();
                TrieNode triePrefix = dict.findNode(prefix);

                if (triePrefix != null) {
                    extendRight(prefix, triePrefix, anchor, tray,
                        crschks, allValidMoves, resultBoard, true);
                }

            }
            else {

                int limit = anchor.getDistanceToEdges()[3];

                findLeftParts("", dict.getTrieRoot(), anchor, tray,
                        crschks, allValidMoves, resultBoard, limit);
            }
        }

        for (Word word : allValidMoves) {

            resultBoard = new Board(origBoard);
            resultBoard.getWordGraph().insert(word);
            resultBoard.updateBoard();
            resultBoard.linkTilesToGraphNodes();

            int scoreVal = helper.calculateScore(origBoard, resultBoard, word);
            word.setScoreVal(scoreVal);

            if (highestScoreWord == null ||
                scoreVal > highestScoreWord.getScoreVal())
            {
                highestScoreWord = word;
            }
        }

        return highestScoreWord;
    }

    private void findUpParts(String prefix, TrieNode node, BoardTile tile,
    ArrayList<Character> tray, HashMap<BoardTile, Set<Character>> crosschecks,
    ArrayList<Word> allValidMoves, Board board, int limit)
    {
//        System.out.println("DEBUG>>            findUpParts");
//        String reversedPrefix = new StringBuilder(prefix).reverse().toString();
        ArrayList<Character> tempTray = new ArrayList<>(tray);
        extendDown(prefix, node, tile, tempTray,
                crosschecks, allValidMoves, board, false);

        if (limit > 0) {

            Map<Character, TrieNode> children = node.getChildren();

            for (Map.Entry<Character, TrieNode> entry : children.entrySet()) {

                Character nextLetter = entry.getKey();
                TrieNode nextNode = entry.getValue();

//                System.out.println("DEBUG>> findUpParts " + nextLetter +
//                        " " + tray.contains(nextLetter));

                if (tray.contains(nextLetter)) {

                    tray.remove(nextLetter);

                    findUpParts(prefix + nextLetter, nextNode, tile, tray,
                            crosschecks, allValidMoves, board,limit - 1);

                    tray.add(nextLetter);
                }
            }
        }
    }

    private void findLeftParts(String prefix, TrieNode node, BoardTile tile,
    ArrayList<Character> tray, HashMap<BoardTile, Set<Character>> crosschecks,
    ArrayList<Word> allValidMoves, Board board, int limit)
    {
        extendRight(prefix, node, tile, tray,
                crosschecks, allValidMoves, board, false);

        if (limit > 0) {

            Map<Character, TrieNode> children = node.getChildren();

            for (Map.Entry<Character, TrieNode> entry : children.entrySet()) {

                char nextLetter = entry.getKey();
                TrieNode nextNode = entry.getValue();

                if (tray.contains(nextLetter)) {

                    tray.remove(Character.valueOf(nextLetter));

                    findLeftParts(prefix + nextLetter, nextNode, tile,
                            tray, crosschecks, allValidMoves,
                                board,limit - 1);

                    tray.add(nextLetter);
                }
            }
        }
    }

    private void extendDown(String word, TrieNode node, BoardTile tile,
    ArrayList<Character> tray, HashMap<BoardTile, Set<Character>> crosschecks,
    ArrayList<Word> allValidMoves, Board board, boolean isAnchored)
    {
//        System.out.println("DEBUG>> " + word + " EXTENDING DOWN");

        if (tile == null) {
//            System.out.println("DEBUG>> BASE CASE");
            return;
        }

//        System.out.println("DEBUG>> tileIsEmpty " + tile.isEmptyTile());
        if (tile.isEmptyTile()) {

//            System.out.println("DEBUG>> nodeIsEndOfWord " + node.isEndOfWord());

            Map<Character, TrieNode> children = node.getChildren();

            for (Map.Entry<Character, TrieNode>
                    entry : children.entrySet())
            {
                char   nextLetter = entry.getKey();
                TrieNode nextNode = entry.getValue();

                if (tray.contains(nextLetter)) {

                    Set<Character> validLetters = crosschecks.get(tile);
                    if (validLetters == null ||
                            validLetters.contains(nextLetter))
                    {
                        String newWord = word + nextLetter;

                        if (nextNode.isEndOfWord()) {

                            int x = tile.getCoordinate().x();
                            int y = tile.getCoordinate().y();
                            int startY = y + word.length();

//                            System.out.println("        tile(y)=" + y +
//                                    ", word='" + word + "', length=" + word.length() +
//                                    ", calculated startY=" + startY);

                            if (startY <= board.getDimension()) {

                                Coordinate start =
                                    board.getCoordinate(new Pair<>(x, startY));
                                Coordinate end = tile.getCoordinate();

                                Character[] wordtoCharacters
                                        = newWord.chars().mapToObj(c ->
                                        (char) c).toArray(Character[]::new);
//                        System.out.println("DEBUG>> " + start + " " + end +
//                                " " + Arrays.toString(wordtoCharacters));
                                Word validMove = new
                                    Word(board, wordtoCharacters, start, end);
                                allValidMoves.add(validMove);
                            }

                        }

                        tray.remove(Character.valueOf(nextLetter));

                        extendDown(newWord, nextNode, tile.down(), tray,
                                crosschecks, allValidMoves, board, isAnchored);

                        tray.add(nextLetter);
                    }
                }
            }
//            if (!word.isEmpty() && !isAnchored) {
//                extendDown(word, node, tile.down(), tray,
//                        crosschecks, allValidMoves, board, isAnchored);
//            }
        }
        else {

            char existingLetter = tile.getLetter();
            TrieNode nextNode = node.getChildren().get(existingLetter);

            if (nextNode != null) {

                String newWord = word + existingLetter;

                if (nextNode.isEndOfWord()) {
                    int x = tile.getCoordinate().x();
                    int y = tile.getCoordinate().y();
                    int startY = y + word.length();

                    if (startY <= board.getDimension()) {

                        Coordinate start
                                = board.getCoordinate(new Pair<>(x, startY));
                        Coordinate end
                                = board.getCoordinate(new Pair<>(x, y));

                        if (start != null && end != null) {

                            Character[] wordtoCharacters
                                    = newWord.chars().mapToObj(c ->
                                    (char)c).toArray(Character[]::new);

                            Word validMove
                                = new Word(board, wordtoCharacters, start, end);
                            allValidMoves.add(validMove);
                        }
                    }
                }

                extendDown(newWord, nextNode, tile.down(), tray, crosschecks,
                        allValidMoves, board, true);
            }
        }
    }

    private void extendRight(String word, TrieNode node, BoardTile tile,
    ArrayList<Character> tray, HashMap<BoardTile, Set<Character>> crosschecks,
    ArrayList<Word> allValidMoves, Board board, boolean isAnchored)
    {
//        System.out.println("DEBUG>> " + word + " EXTENDING RIGHT");

        if (tile == null) {
//            System.out.println("DEBUG>> BASE CASE");
            return;
        }

        if (tile.isEmptyTile()) {
            Map<Character, TrieNode> children = node.getChildren();

            for (Map.Entry<Character, TrieNode> entry : children.entrySet()) {
                char nextLetter = entry.getKey();
                TrieNode nextNode = entry.getValue();

                if (tray.contains(nextLetter)) {
                    Set<Character> validLetters = crosschecks.get(tile);
                    if (validLetters == null ||
                            validLetters.contains(nextLetter))
                    {

                        String newWord = word + nextLetter;

                        if (nextNode.isEndOfWord()) {
                            int x = tile.getCoordinate().x();
                            int y = tile.getCoordinate().y();
                            int startX = x - word.length();

                            if (startX >= 1) {
                                Coordinate start =
                                    board.getCoordinate(new Pair<>(startX, y));
                                Coordinate end = tile.getCoordinate();

                                Character[] wordtoCharacters
                                        = newWord.chars().mapToObj(c ->
                                            (char) c).toArray(Character[]::new);
                                Word validMove = new Word
                                        (board, wordtoCharacters, start, end);
                                allValidMoves.add(validMove);
                            }
                        }

                        tray.remove(Character.valueOf(nextLetter));
                        extendRight(newWord, nextNode, tile.right(), tray,
                                crosschecks, allValidMoves, board, isAnchored);
                        tray.add(nextLetter);
                    }
                }
            }
        }
        else {
            char existingLetter = tile.getLetter();
            TrieNode nextNode = node.getChildren().get(existingLetter);

            if (nextNode != null) {
                String newWord = word + existingLetter;

                if (nextNode.isEndOfWord()) {
                    int x = tile.getCoordinate().x();
                    int y = tile.getCoordinate().y();

                    int startX = x - word.length();

                    if (startX >= 1) {
                        Coordinate start
                                = board.getCoordinate(new Pair<>(startX, y));
                        Coordinate end = tile.getCoordinate();

                        if (start != null && end != null) {
                            Character[] wordtoCharacters
                                    = newWord.chars().mapToObj(c ->
                                        (char) c).toArray(Character[]::new);
                            Word validMove
                                = new Word(board, wordtoCharacters, start, end);
                            allValidMoves.add(validMove);
                        }
                    }
                }
                extendRight(newWord, nextNode, tile.right(), tray, crosschecks,
                        allValidMoves, board, true);
            }
        }
    }

    // Vertical crosschecks of a horizontal play
    private HashMap<BoardTile,Set<Character>>
    getVertCrossCheckSets(ArrayList<BoardTile> ts)
    {

        HashMap<BoardTile, Set<Character>> crossCheckSets = new HashMap<>();

        for (BoardTile tile : ts) {

            StringBuilder prefixBuilder = new StringBuilder();
            StringBuilder suffixBuilder = new StringBuilder();

            BoardTile t;
            String prefix;
            String suffix;

            Set<Character> letterSet = new HashSet<>();

            t = tile;

            while (t.left() != null && !t.left().isEmptyTile()) {
                t = t.left();
                prefixBuilder.insert(0, t.getLetter());
            }
            prefix = prefixBuilder.toString();

            t = tile;

            while (t.right() != null && !t.right().isEmptyTile()) {
                t = t.right();
                suffixBuilder.append(t.getLetter());
            }
            suffix = suffixBuilder.toString();

            if (!prefix.isEmpty() || !suffix.isEmpty()) {
                for (char letter = 'A'; letter <='Z'; letter++) {

                    String potentialWord = prefix + letter + suffix;

                    if (dict.validWord(potentialWord)) {
                        letterSet.add(letter);
                    }
                }
            }

            crossCheckSets.put(tile, letterSet);
        }

        return crossCheckSets;
    }

    // Horizontal crosschecks of a vertical play
    private HashMap<BoardTile,Set<Character>>
    getHorizCrossCheckSets(ArrayList<BoardTile> ts)
    {

        HashMap<BoardTile, Set<Character>> crossCheckSets = new HashMap<>();

        for (BoardTile tile : ts) {

            StringBuilder prefixBuilder = new StringBuilder();
            StringBuilder suffixBuilder = new StringBuilder();

            BoardTile t;
            String prefix;
            String suffix;

            t = tile;

            while (t.up() != null && !t.up().isEmptyTile()) {
                t = t.up();
                prefixBuilder.insert(0, t.getLetter());
            }
            prefix = prefixBuilder.toString();

            t = tile;

            while (t.down() != null && !t.down().isEmptyTile()) {
                t = t.down();
                suffixBuilder.append(t.getLetter());
            }
            suffix = suffixBuilder.toString();

            if (!prefix.isEmpty() || !suffix.isEmpty()) {

                Set<Character> letterSet = new HashSet<>();

                for (char letter = 'A'; letter <='Z'; letter++) {

                    String potentialWord = prefix + letter + suffix;

                    if (dict.validWord(potentialWord)) {
                        letterSet.add(letter);
                    }
                }
                crossCheckSets.put(tile, letterSet);
            }
            else {
                crossCheckSets.put(tile, null);
            }


        }

        return crossCheckSets;
    }

    private ArrayList<BoardTile> getAnchorTiles(Board board) {

        ArrayList<BoardTile> anchors = new ArrayList<>();

        for (int i = 1; i <= board.getDimension(); i++) {
            for (int j = 1; j <= board.getDimension(); j++) {

                Pair<Integer,Integer> xy = new Pair<>(i, j);
                BoardTile tile = board.boardTileAt(board.getCoordinate(xy));


                if (false) {
                    System.out.println("DEBUG>> " + tile.getCoordinate() +
                    " UP " + (tile.up() == null)
                    + " RIGHT " + (tile.right() == null) + " DOWN " +
                    (tile.down() == null) + " LEFT " + (tile.left() == null));
                }

                if (tile.isEmptyTile()) {

                    if (tile.up() != null &&
                        tile.up().isPlayableTile())
                    {
                        anchors.add(tile);
//                        System.out.println("DEBUG>> UP PLAYABLE" +
//                                "\n        ANCHOR FOUND AT " +
//                                tile.getCoordinate().toString());
                    }
                    else if (tile.right() != null &&
                             tile.right().isPlayableTile())
                    {
                        anchors.add(tile);
//                        System.out.println("DEBUG>> RIGHT PLAYABLE" +
//                                "\n        ANCHOR FOUND AT " +
//                                tile.getCoordinate().toString());
                    }
                    else if (tile.down() != null &&
                             tile.down().isPlayableTile())
                    {
                        anchors.add(tile);
//                        System.out.println("DEBUG>> DOWN PLAYABLE" +
//                                "\n        ANCHOR FOUND AT " +
//                                tile.getCoordinate().toString());
                    }
                    else if (tile.left() != null &&
                             tile.left().isPlayableTile())
                    {
                        anchors.add(tile);
//                        System.out.println("DEBUG>> LEFT PLAYABLE" +
//                                "\n        ANCHOR FOUND AT " +
//                                tile.getCoordinate().toString());
                    }
                }
            }
        }
        return anchors;
    }

    private void outputResults
            (Board originalBoard, Board resultBoard, Word word)
    {
        resultBoard.getWordGraph().insert(word);

        String output = "Solution " + word.getString().toLowerCase() + " has " +
                word.getScoreVal() + " points";
        System.out.println(output);
        System.out.println("Solution board:");
        resultBoard.printBoard();
    }

    private void boardSetup(Board board) {

        board.updateBoard();
        board.setAllAdjacents();
        board.linkTilesToGraphNodes();
    }
}
