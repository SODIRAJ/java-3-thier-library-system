package comp2450.logic;

import comp2450.model.MediaCategory;
import comp2450.model.MediaType;
import comp2450.model.ResourcesType;
import comp2450.model.Coordinate;
import comp2450.model.LibraryMap;
import comp2450.model.Media;
import comp2450.model.Resources;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Utility class for building and initializing library components such as resources, media, and map layout.
 */
public class LibraryBuilder {

    /**
     * Loads resource data from a file and returns a list of Resources.
     * Each line in the file must contain: name,type,y,x
     *
     */
    public static  ArrayList<Resources>  loadResourcesFromFileTest() {
        ArrayList<Resources> resources = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(
                "src/main/resources/files/resources.txt"))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                // Skip lines that don't have exactly 4 parts
                if (parts.length != 4) continue;

                String name = parts[0].trim();
                ResourcesType type = ResourcesType.valueOf(parts[1].trim());
                int x = Integer.parseInt(parts[3].trim());
                int y = Integer.parseInt(parts[2].trim());

                Resources resource = new Resources(name, type,new Coordinate(x, y));
                resources.add(resource);
            }

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
        return resources;
    }

    /**
     * Loads media data from a file and returns a list of Media.
     * Each line in the file must contain: name,type,total,category,y,x
     *
     */
    public static  ArrayList<Media> loadMediaFromFileTest() {
         ArrayList<Media> medias = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(
                "src/main/resources/files/media.txt"))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                // Skip lines that don't have exactly 6 parts
                if (parts.length != 6) continue;

                String name = parts[0].trim();
                MediaType type = MediaType.valueOf(parts[1].trim());
                int total = Integer.parseInt(parts[2].trim());
                MediaCategory category = MediaCategory.valueOf(parts[3].trim());
                int x = Integer.parseInt(parts[5].trim());
                int y = Integer.parseInt(parts[4].trim());

                Media media = new Media(name, type, total, category, new Coordinate(x, y));

                medias.add(media);
            }

        } catch (IOException e) {
            System.err.println("Error reading media file: " + e.getMessage());
        }
        return medias;
    }


    /**
     * Builds and returns a default library map using a predefined layout.
     * The layout uses characters to represent different types of tiles:
     * '.' for walkable paths, '#' for walls, 'K' for entrance, etc.
     *
     * @return a fully initialized LibraryMap object
     */
    public static LibraryMap buildDefaultMap() {
        char[][] layout = {
                {'K', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.'},
                {' ', '.', '#', ' ', '.', '#', ' ', '.', '#', ' ', '.', ' '},
                {' ', '.', '#', '#', '.', '#', ' ', '.', '#', ' ', '.', ' '},
                {' ', '.', '#', ' ', '.', '#', ' ', '.', '#', ' ', '.', ' '},
                {' ', '.', '#', '#', '.', '#', ' ', '.', '#', ' ', '.', ' '},
                {' ', '.', '#', ' ', '.', '#', ' ', '.', '#', ' ', '.', ' '},
                {' ', '.', '.', '.', '.', '.', ' ', '.', '.', '.', '.', ' '},
                {' ', '.', '#', '#', '.', '#', ' ', '.', '#', ' ', '.', ' '},
                {' ', '.', '#', ' ', '.', '#', ' ', '.', '#', ' ', '.', ' '},
                {' ', '.', '#', '#', '.', '#', ' ', '.', '#', ' ', '.', ' '},
                {' ', '.', '#', ' ', '.', '#', ' ', '.', ' ', ' ', '.', ' '}
        };

        int rows = layout.length;
        int cols = layout[0].length;
        LibraryMap map = new LibraryMap(rows, cols);
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                map.setCell(x, y, layout[y][x]);
            }
        }

        return map;
    }
}