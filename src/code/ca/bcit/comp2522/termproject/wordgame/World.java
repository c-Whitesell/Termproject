package ca.bcit.comp2522.termproject.wordgame;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * All of the countries in the game, loaded from the data files.
 *
 * The countries are stored in a HashMap whose key is the country name.
 * Each data file holds blocks of four lines separated by blank lines:
 * a "Name:Capital" line followed by three fact lines.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class World
{
    /* there is no country data file for the letter x */
    private static final String FILE_LETTERS       = "abcdefghijklmnopqrstuvyz";
    private static final String FILE_EXTENSION     = ".txt";
    private static final int    FACTS_PER_COUNTRY  = 3;
    private static final int    LINES_PER_COUNTRY  = FACTS_PER_COUNTRY + 1;
    private static final char   NAME_SEPARATOR     = ':';
    private static final char   BYTE_ORDER_MARK    = '\uFEFF';

    private final Map<String, Country> countries;
    private final List<String>         countryNames;

    /**
     * Loads every country from the data files in a directory.
     *
     * @param directoryName the directory holding a.txt, b.txt, ...
     * @throws IOException if a file cannot be read, is not in the expected
     *                     format, or if no countries are found
     * @throws IllegalArgumentException if directoryName is null
     */
    public World(final String directoryName) throws IOException
    {
        if(directoryName == null)
        {
            throw new IllegalArgumentException("The directory name must not be null");
        }

        countries    = new HashMap<>();
        countryNames = new ArrayList<>();

        for(int i = 0; i < FILE_LETTERS.length(); i++)
        {
            loadFile(new File(directoryName, FILE_LETTERS.charAt(i) + FILE_EXTENSION));
        }

        if(countries.isEmpty())
        {
            throw new IOException("No countries were found in " + directoryName);
        }
    }

    /**
     * @return the number of countries loaded
     */
    public int getNumCountries()
    {
        return countries.size();
    }

    /**
     * Picks a country at random. Every country is equally likely, and the
     * same country can be picked more than once.
     *
     * @param random the source of randomness
     * @return a randomly chosen country
     */
    public Country getRandomCountry(final Random random)
    {
        final String name;

        name = countryNames.get(random.nextInt(countryNames.size()));

        return countries.get(name);
    }

    private void loadFile(final File file) throws IOException
    {
        final List<String> lines;
        int                index;

        lines = readLines(file);
        index = 0;

        while(index < lines.size())
        {
            if(lines.get(index).isEmpty())
            {
                index++;
            }
            else
            {
                addCountry(file, lines, index);
                index += LINES_PER_COUNTRY;
            }
        }
    }

    private static List<String> readLines(final File file) throws IOException
    {
        final List<String> lines;

        lines = new ArrayList<>();

        try(BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8)))
        {
            String line;

            line = reader.readLine();

            while(line != null)
            {
                if(lines.isEmpty() && !line.isEmpty() && line.charAt(0) == BYTE_ORDER_MARK)
                {
                    line = line.substring(1);
                }

                lines.add(line.trim());
                line = reader.readLine();
            }
        }
        catch(final IOException e)
        {
            throw new IOException("Could not read " + file.getPath() + ": " + e.getMessage());
        }

        return lines;
    }

    private void addCountry(final File         file,
                            final List<String> lines,
                            final int          index) throws IOException
    {
        final String   header;
        final int      separatorIndex;
        final String   name;
        final String   capital;
        final String[] facts;

        if(index + LINES_PER_COUNTRY > lines.size())
        {
            throw formatError(file, index, "the entry is incomplete");
        }

        header         = lines.get(index);
        separatorIndex = header.indexOf(NAME_SEPARATOR);

        if(separatorIndex < 0)
        {
            throw formatError(file, index, "expected a line like Country:Capital");
        }

        name    = header.substring(0, separatorIndex).trim();
        capital = header.substring(separatorIndex + 1).trim();

        if(name.isEmpty() || capital.isEmpty())
        {
            throw formatError(file, index, "the country name or capital is missing");
        }

        if(countries.containsKey(name))
        {
            throw formatError(file, index, name + " appears more than once");
        }

        facts = readFacts(file, lines, index);

        countries.put(name, new Country(name, capital, facts));
        countryNames.add(name);
    }

    private static String[] readFacts(final File         file,
                                      final List<String> lines,
                                      final int          headerIndex) throws IOException
    {
        final String[] facts;

        facts = new String[FACTS_PER_COUNTRY];

        for(int i = 0; i < FACTS_PER_COUNTRY; i++)
        {
            facts[i] = lines.get(headerIndex + 1 + i);

            if(facts[i].isEmpty())
            {
                throw formatError(file, headerIndex + 1 + i, "a fact is missing");
            }
        }

        return facts;
    }

    private static IOException formatError(final File   file,
                                           final int    index,
                                           final String problem)
    {
        return new IOException("Problem in " + file.getName() + " at line " +
                               (index + 1) + ": " + problem);
    }
}
