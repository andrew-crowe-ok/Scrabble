/**
 * Andrew Crowe
 * 9/27/2025
 *
 * A class that stores location information as integers.
 */

package boards;

import java.util.Objects;

public final class Coordinate {
    private final int x;
    private final int y;
    private final int boardSize;

    // Constructor
    public Coordinate(int x, int y, int boardSize) {
        this.x = x;
        this.y = y;
        this.boardSize = boardSize;
    }

    // Copy constructor
    public Coordinate(Coordinate other) {
        this.x = other.x;
        this.y = other.y;
        this.boardSize = other.boardSize;
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    public int boardSize() {
        return boardSize;
    }

    public void printCoordinate() {
        System.out.print("(" + x + ", " + y + ") ");
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Coordinate) obj;
        return this.x == that.x &&
                this.y == that.y &&
                this.boardSize == that.boardSize;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, boardSize);
    }

    @Override
    public String toString() {
        return "Coordinate[" +
                "x=" + x + ", " +
                "y=" + y + ']';
    }

}