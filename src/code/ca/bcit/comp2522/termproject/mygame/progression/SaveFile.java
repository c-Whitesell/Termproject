package ca.bcit.comp2522.termproject.mygame.progression;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Reads and writes SaveData as a small text file of "key=value" lines.
 *
 * Saving is made safe in two ways:
 * - the new data is written to a temporary file first, which then replaces
 *   the old save, so a crash halfway through can never leave half a file
 * - a missing file means a new player; a damaged file is kept as a .bak
 *   copy and the game starts fresh instead of crashing
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class SaveFile
{
    private static final String HEADER          = "# MyGame save file. Editing it by hand may reset your progress.";
    private static final String SEPARATOR       = "=";
    private static final String LIST_SEPARATOR  = ",";
    private static final String BACKUP_SUFFIX   = ".bak";
    private static final String TEMP_SUFFIX     = ".tmp";
    private static final String EMBERS          = "embers";
    private static final String UNLOCKS         = "unlocks";
    private static final String RUNS            = "runs";
    private static final String BEST            = "best";
    private static final String COMPLETED       = "completed";
    private static final String VOLUME          = "volume";
    private static final String FULLSCREEN      = "fullscreen";
    private static final String DAMAGE_NUMBERS  = "damage_numbers";

    private final Path path;

    /**
     * Builds a save file.
     *
     * @param fileName the file to use, relative to the project folder
     * @throws IllegalArgumentException if fileName is null
     */
    public SaveFile(final String fileName)
    {
        if(fileName == null)
        {
            throw new IllegalArgumentException("The file name must not be null");
        }

        this.path = Paths.get(fileName);
    }

    /**
     * Reads the saved progress. Never fails: a missing file gives a new
     * player's progress, and a damaged one is backed up and replaced by a
     * new player's progress, with a message explaining what happened.
     *
     * @return the saved progress
     */
    public SaveData load()
    {
        if(!Files.exists(path))
        {
            return SaveData.createNew();
        }

        try
        {
            return parse(Files.readAllLines(path, StandardCharsets.UTF_8));
        }
        catch(final IOException | IllegalArgumentException e)
        {
            System.out.println("The save file " + path + " is damaged (" + e.getMessage() + ").");
            backUpDamagedFile();

            return SaveData.createNew();
        }
    }

    /**
     * Writes the progress, replacing the previous save.
     *
     * @param data the progress to save
     * @throws IOException if the file cannot be written
     */
    public void save(final SaveData data) throws IOException
    {
        final Path temporary;

        temporary = Paths.get(path + TEMP_SUFFIX);

        try(BufferedWriter writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8))
        {
            writer.write(HEADER);
            writer.newLine();
            writeLine(writer, EMBERS, String.valueOf(data.getEmbers()));
            writeLine(writer, UNLOCKS, String.join(LIST_SEPARATOR, data.getUnlocks()));
            writeLine(writer, RUNS, String.valueOf(data.getRunsPlayed()));
            writeLine(writer, BEST, String.valueOf(data.getBestBossesDefeated()));
            writeLine(writer, COMPLETED, String.valueOf(data.getGauntletsCompleted()));
            writeLine(writer, VOLUME, String.valueOf(data.getVolume()));
            writeLine(writer, FULLSCREEN, String.valueOf(data.isFullscreen()));
            writeLine(writer, DAMAGE_NUMBERS, String.valueOf(data.isShowDamageNumbers()));
        }

        try
        {
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch(final AtomicMoveNotSupportedException e)
        {
            /* some file systems cannot swap files in one step; a normal move still works */
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * @return the path of the save file
     */
    public Path getPath()
    {
        return path;
    }

    private static void writeLine(final BufferedWriter writer,
                                  final String         key,
                                  final String         value) throws IOException
    {
        writer.write(key + SEPARATOR + value);
        writer.newLine();
    }

    /*
     * Turns the lines into save data. Blank lines and # comments are
     * skipped and unknown keys are ignored (so older saves still load);
     * missing keys keep a new player's values. A line without "=" or a
     * value that is not a valid number counts as damage.
     */
    private static SaveData parse(final List<String> lines)
    {
        final Map<String, String> values;
        final SaveData            fresh;
        final Set<String>         unlocks;
        final SaveData            data;

        values = new HashMap<>();
        fresh  = SaveData.createNew();

        for(final String rawLine : lines)
        {
            final String line;
            final int    separator;

            line = rawLine.trim();

            if(line.isEmpty() || line.startsWith("#"))
            {
                continue;
            }

            separator = line.indexOf(SEPARATOR);

            if(separator < 0)
            {
                throw new IllegalArgumentException("unexpected line \"" + line + "\"");
            }

            values.put(line.substring(0, separator).trim(), line.substring(separator + 1).trim());
        }

        unlocks = new LinkedHashSet<>(fresh.getUnlocks());

        if(values.containsKey(UNLOCKS))
        {
            unlocks.addAll(Arrays.stream(values.get(UNLOCKS).split(LIST_SEPARATOR))
                                 .map(String::trim)
                                 .filter(id -> !id.isEmpty())
                                 .collect(Collectors.toList()));
        }

        data = new SaveData(number(values, EMBERS, fresh.getEmbers()),
                            unlocks,
                            number(values, RUNS, fresh.getRunsPlayed()),
                            number(values, BEST, fresh.getBestBossesDefeated()),
                            number(values, COMPLETED, fresh.getGauntletsCompleted()));

        data.setVolume(number(values, VOLUME, fresh.getVolume()));
        data.setFullscreen(flag(values, FULLSCREEN, fresh.isFullscreen()));
        data.setShowDamageNumbers(flag(values, DAMAGE_NUMBERS, fresh.isShowDamageNumbers()));

        return data;
    }

    private static boolean flag(final Map<String, String> values,
                                final String              key,
                                final boolean             defaultValue)
    {
        final String value;

        if(!values.containsKey(key))
        {
            return defaultValue;
        }

        value = values.get(key);

        if(!value.equals("true") && !value.equals("false"))
        {
            throw new IllegalArgumentException(key + " must be true or false");
        }

        return Boolean.parseBoolean(value);
    }

    /* Integer.parseInt throws NumberFormatException, a kind of IllegalArgumentException */
    private static int number(final Map<String, String> values,
                              final String              key,
                              final int                 defaultValue)
    {
        if(!values.containsKey(key))
        {
            return defaultValue;
        }

        return Integer.parseInt(values.get(key));
    }

    private void backUpDamagedFile()
    {
        final Path backup;

        backup = Paths.get(path + BACKUP_SUFFIX);

        try
        {
            Files.copy(path, backup, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("A copy was kept as " + backup + ". Starting with fresh progress.");
        }
        catch(final IOException e)
        {
            System.out.println("Starting with fresh progress. (The damaged file could not be copied.)");
        }
    }
}
