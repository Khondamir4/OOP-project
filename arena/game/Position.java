package arena.game;

/** Immutable row/column coordinate on the board. */
public record Position(int row, int column) {

    public int distanceTo(Position other) {
        return Math.abs(row - other.row) + Math.abs(column - other.column);
    }
}

