package comp2450.logic;

import com.google.common.base.Preconditions;
import comp2450.exception.InvalidCoordinateException;
import comp2450.model.Coordinate;
import comp2450.model.LinkedListStack;
import ca.umanitoba.cs.comp2450.stack.Stack;
import java.util.*;

/**
 * Implements a depth-first search (DFS) pathfinding algorithm on a 2D character map.
 * Walkable tiles include '.', 'K', and the destination if it's a space (' ').
 */

public class PathFinder {
    private final char[][] map;
    private boolean[][] visited;
    private final int rows, cols;

    /**
     * Constructs a PathFinder with the given map and validates its structure.
     *
     * @param map the 2D character array representing the map
     */

    public PathFinder(char[][] map) {
        this.map = map;
        this.rows = map.length;
        this.cols = map[0].length;
        validatePathFinderState();
    }

    /**
     * Finds a path from the start coordinate to the end coordinate using DFS.
     *
     * @param start the starting coordinate
     * @param end the destination coordinate
     * @return a list of coordinates representing the path, or an empty list if no path is found
     */

    public ArrayList<Coordinate> findPath(Coordinate start, Coordinate end) throws InvalidCoordinateException {
        if (end.x() >= cols || end.y() >=rows || end.y() <0 || end.x() < 0 || (end.x() == 0 && end.y() ==0)){
            throw new InvalidCoordinateException("Invalid Coordinate");
        }
        validatePathFinderState();
        Stack<ArrayList<Coordinate>> stack = new LinkedListStack<>();
        ArrayList<Coordinate> initialPath = new ArrayList<>();
        initialPath.add(start);
        stack.push(initialPath);
        this.visited = new boolean[rows][cols];

        while (!stack.isEmpty()) {
            ArrayList<Coordinate> currentPath = stack.pop();
            Coordinate current = currentPath.get(currentPath.size() - 1);

            if (isValid(current.x(), current.y(),end)) {

                if (current.equals(end)) {
                    return currentPath;
                }
                visited[current.y()][current.x()] = true;

                for (Coordinate neighbor : getUnvisitedNeighbors(current, end)) {
                    ArrayList<Coordinate> newPath = new ArrayList<>(currentPath);
                    newPath.add(neighbor);
                    stack.push(newPath);
                }
            }
        }

        return new ArrayList<>();
    }

    /**
     * Returns a list of valid, unvisited neighboring coordinates from the current position.
     *
     * @param c the current coordinate
     * @param end the destination coordinate
     * @return a list of valid neighbors
     */

    private ArrayList<Coordinate> getUnvisitedNeighbors(Coordinate c, Coordinate end) {
        ArrayList<Coordinate> neighbors = new ArrayList<>();
        int[][] directions = {{0,1},{1,0},{0,-1},{-1,0}}; // Right, Down, Left, Up

        for (int[] d : directions) {
            int y = c.y() + d[0];
            int x = c.x() + d[1];

            if (isValid(x, y,end)) {
                neighbors.add(new Coordinate(x, y));
            }
        }

        return neighbors;
    }

    /**
     * Checks whether a coordinate is within bounds, not yet visited (unless it's the end),
     * and on a walkable tile.
     *
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param end the destination coordinate
     * @return true if the coordinate is valid for traversal
     */

    private boolean isValid(int x, int y, Coordinate end) {
        return x >= 0 && x < cols &&
                y >= 0 && y < rows &&
                (!visited[y][x] || (x == end.x() && y == end.y())) &&
                (map[y][x] == '.' || map[y][x] == 'K' || (x == end.x() && y == end.y() && map[y][x] == ' '));
    }

    /**
     * Validates the internal structure of the map.
     * Ensures consistent row lengths and only allowed symbols.
     *
     * @throws IllegalStateException if the map is malformed
     */

    private void validatePathFinderState() {
        Preconditions.checkState(rows == map.length, "Row count mismatch.");
        Preconditions.checkState(cols == map[0].length, "Column count mismatch.");

        for (int y = 0; y < rows; y++) {
            Preconditions.checkState(map[y].length == cols, "Inconsistent row length at row " + y);
            for (int x = 0; x < cols; x++) {
                char cell = map[y][x];
                Preconditions.checkState(
                        cell == '.' || cell == '#' || cell == 'K' || cell == ' ',
                        "Invalid map symbol at (" + x + "," + y + "): " + cell
                );
            }
        }
    }


}
