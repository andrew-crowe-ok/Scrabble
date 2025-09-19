public class BoardTile {

    boolean edgeTile;
    boolean playableTile;

    Character letter = null;

    private int wordMult = 1;
    private int letterMult = 1;
    private int scoreValue = 1;

    BoardTile up;
    BoardTile down;
    BoardTile left;
    BoardTile right;

    Coordinate position;

    BoardTile(int wM, int lM, Coordinate position) {

        this.position = position;
        
        int x = position.x();
        int y = position.y();
        int edge = position.boardSize();
        
        if (x == 1) {
            edgeTile = true;
            playableTile = false;
            left = null;
            // right = ;
        }
        else if (x == edge) {
            edgeTile = true;
            playableTile = false;
            right = null;
            // left = ;
        }
        
        if (y == 1) {
            edgeTile = true;
            playableTile = false;
            down = null;
        }
        else if (y == edge) {
            edgeTile = true;
            playableTile = false;
            up = null;
        }
    }

    public void setCharacter(Character c) {
        letter = c;
    }

    public void setPlayableTile(boolean bool) {
        playableTile = bool;
    }

    public boolean isEdgeTile() {
        return edgeTile;
    }

    public boolean isPlayableTile() {
        return playableTile;
    }

    public int getWordMult() {
        return wordMult;
    }

    public int getLetterMult() {
        return letterMult;
    }

    public int getScoreValue() {
        return scoreValue;
    }
}
