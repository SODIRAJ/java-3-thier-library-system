package comp2450.model;


import com.google.common.base.Preconditions;

/**
 * Represents a 2D character-based map of the library layout.
 * Each cell in the grid can hold a symbol representing a resource, wall, path, etc.
 */
public class LibraryMap {

    private final char[][] grid;

    /**
     * Constructs a LibraryMap with the specified number of rows and columns.
     * Initializes the grid and validates its structure.
     *
     * @param rows the number of rows in the map
     * @param cols the number of columns in the map
     */
    public LibraryMap(int rows, int cols) {
        grid = new char[rows][cols];
        validateMap();
    }

    /**
     * Sets a symbol at the specified (x, y) coordinate in the grid.
     *
     * @param x the column index (horizontal position)
     * @param y the row index (vertical position)
     * @param symbol the character to place in the cell
     * @throws IllegalStateException if the coordinates are out of bounds
     */
    public void setCell(int x, int y, char symbol) {
        validateCellAccess(x, y);
        grid[y][x] = symbol;
    }

    /**
     * Returns the entire 2D grid of the library map.
     *
     * @return the character grid
     */
    public char[][] getGrid() {
        return grid;
    }

    /**
     * Validates that the specified (x, y) coordinate is within the bounds of the grid.
     *
     * @param x the column index to check
     * @param y the row index to check
     * @throws IllegalStateException if x or y is out of bounds
     */
    private void validateCellAccess(int x, int y) {
        Preconditions.checkState(y >= 0 && y < grid.length, "Y coordinate out of bounds.");
        Preconditions.checkState(x >= 0 && x < grid[0].length, "X coordinate out of bounds.");
    }

    /**
     * Validates that the grid is properly initialized and has at least one row and one column.
     *
     * @throws IllegalStateException if the grid is null or empty
     */
    private void validateMap() {
        Preconditions.checkState(grid != null, "Map must have at least one row.");
        Preconditions.checkState(grid[0].length > 0, "Map must have at least one column.");
    }
}
