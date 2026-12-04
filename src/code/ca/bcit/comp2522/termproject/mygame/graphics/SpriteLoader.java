package ca.bcit.comp2522.termproject.mygame.graphics;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * Loads pixel-art sprites drawn as text, so the placeholder art can be
 * changed in any text editor without touching code.
 *
 * A sprite file has a palette line, then a grid with one character per
 * pixel:
 * <pre>
 * # comment lines start with #
 * palette: .=transparent B=#4fc3f7 W=#ffffff
 * ..BB..
 * .BWWB.
 * ..BB..
 * </pre>
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class SpriteLoader
{
    private static final String PALETTE_PREFIX = "palette:";
    private static final String TRANSPARENT    = "transparent";
    private static final String WHITESPACE     = "\\s+";
    private static final char   COMMENT_START  = '#';

    private SpriteLoader()
    {
    }

    /**
     * Loads every sprite named in a list from a folder.
     *
     * @param folder the folder holding the sprite files
     * @param names  sprite names; "player" is read from player.txt
     * @return the sprites that loaded; missing or broken ones are left out
     *         (with a message), so the game draws plain shapes for them
     */
    public static Map<String, Image> loadAll(final String       folder,
                                             final List<String> names)
    {
        final Map<String, Image> sprites;

        sprites = new HashMap<>();

        for(final String name : names)
        {
            try
            {
                sprites.put(name, load(new File(folder, name + ".txt")));
            }
            catch(final IOException | IllegalArgumentException e)
            {
                System.out.println("The sprite " + name + " could not be loaded (" + e.getMessage() +
                                   "); a plain shape will be drawn instead.");
            }
        }

        return sprites;
    }

    /**
     * Loads one sprite.
     *
     * @param file the sprite file
     * @return the sprite as an image, one image pixel per character
     * @throws IOException              if the file cannot be read
     * @throws IllegalArgumentException if the file is not in the expected format
     */
    public static Image load(final File file) throws IOException
    {
        final Map<Character, Color> palette;
        final List<String>          rows;

        palette = new HashMap<>();
        rows    = new ArrayList<>();

        try(Scanner scanner = new Scanner(file, StandardCharsets.UTF_8))
        {
            while(scanner.hasNextLine())
            {
                final String line;

                line = scanner.nextLine().trim();

                if(line.isEmpty() || line.charAt(0) == COMMENT_START)
                {
                    continue;
                }

                if(line.startsWith(PALETTE_PREFIX))
                {
                    readPalette(line.substring(PALETTE_PREFIX.length()), palette);
                }
                else
                {
                    rows.add(line);
                }
            }
        }

        return draw(rows, palette);
    }

    /* entries such as "B=#4fc3f7"; Color.web throws IllegalArgumentException for bad colours */
    private static void readPalette(final String                entries,
                                    final Map<Character, Color> palette)
    {
        for(final String entry : entries.trim().split(WHITESPACE))
        {
            final int    separator;
            final String color;

            separator = entry.indexOf('=');

            if(separator != 1)
            {
                throw new IllegalArgumentException("bad palette entry \"" + entry + "\"");
            }

            color = entry.substring(2);

            if(color.equalsIgnoreCase(TRANSPARENT))
            {
                palette.put(entry.charAt(0), Color.TRANSPARENT);
            }
            else
            {
                palette.put(entry.charAt(0), Color.web(color));
            }
        }
    }

    private static Image draw(final List<String>          rows,
                              final Map<Character, Color> palette)
    {
        final int           width;
        final WritableImage image;
        final PixelWriter   pixels;

        if(rows.isEmpty())
        {
            throw new IllegalArgumentException("the sprite has no pixels");
        }

        width  = rows.get(0).length();
        image  = new WritableImage(width, rows.size());
        pixels = image.getPixelWriter();

        for(int y = 0; y < rows.size(); y++)
        {
            final String row;

            row = rows.get(y);

            if(row.length() != width)
            {
                throw new IllegalArgumentException("row " + (y + 1) + " is not " + width + " pixels wide");
            }

            for(int x = 0; x < width; x++)
            {
                final Color color;

                color = palette.get(row.charAt(x));

                if(color == null)
                {
                    throw new IllegalArgumentException("'" + row.charAt(x) + "' is not in the palette");
                }

                pixels.setColor(x, y, color);
            }
        }

        return image;
    }
}
