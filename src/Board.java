import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;

public class Board {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String fileIn = scanner.nextLine();

        int dimension = 7;
        List<ArrayList<BoardTile>> boardRows = new ArrayList<>();

        /*
        for (int i = 1; i <= dimension; i++) {
            List<BoardTile> row = new ArrayList<>();
            for (int j = 1; j <= dimension; j++) {
                Coordinate position = new Coordinate(i, j, dimension);
                BoardTile node = new BoardTile( , , position);
            }
        }

         */

        while (!Objects.equals(fileIn, "quit")) {

            try (BufferedReader br =
                     new BufferedReader(new FileReader(fileIn))) {

                String line;
                while ((line = br.readLine()) != null) {

                    String[] tiles = line.split(" ");
                    for (int i = 1; i <= dimension; i++) {

                        ArrayList<BoardTile> row = new ArrayList<>();

                        int wordMult = 1;
                        int letterMult = 1;

                        // creates each tile in a row, based on configuration file
                        for (int j = 1; j <= dimension; j++) {

                            Coordinate position =
                                    new Coordinate(i, j, dimension);
                            String t = tiles[j - 1];


                            if (Pattern.matches("\\d\\W", t)) {
                                wordMult = Character.getNumericValue
                                        (t.charAt(0));
                            } else if (Pattern.matches("\\W\\d", t)) {
                                letterMult =
                                        Character.getNumericValue(t.charAt(1));
                            }

                            BoardTile node =
                                new BoardTile(wordMult, letterMult, position);

                            if (Pattern.matches("\\w", t)) {
                                node.setCharacter(t.charAt(0));
                            }

                            row.add(node);

                        }
                        // adds a completed row to the board list
                        boardRows.add(row);
                    }
                }
            } catch (IOException e) {
                System.out.println("file not found");
            }
        }
    }
}
