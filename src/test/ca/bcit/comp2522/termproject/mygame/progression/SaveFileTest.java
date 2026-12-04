package ca.bcit.comp2522.termproject.mygame.progression;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks saving and loading progress, including missing and damaged files.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class SaveFileTest
{
    private static final String FILE_NAME = "test_mygame_save.txt";

    private SaveFile saveFile;

    @BeforeEach
    void setUp() throws IOException
    {
        deleteFiles();
        saveFile = new SaveFile(FILE_NAME);
    }

    @AfterEach
    void tearDown() throws IOException
    {
        deleteFiles();
    }

    @Test
    void missingFileGivesANewPlayer()
    {
        final SaveData data;

        data = saveFile.load();

        assertEquals(0, data.getEmbers());
        assertTrue(data.isUnlocked(AbilityLibrary.BOLT));
        assertFalse(data.isUnlocked(AbilityLibrary.SHATTER));
    }

    @Test
    void savedProgressLoadsBackTheSame() throws IOException
    {
        final SaveData data;
        final SaveData loaded;

        data = SaveData.createNew();
        data.addEmbers(100);
        data.purchase(UnlockCatalog.getAll().get(0));
        data.recordRun(2, true);
        saveFile.save(data);

        loaded = saveFile.load();

        assertEquals(60, loaded.getEmbers());
        assertTrue(loaded.isUnlocked(AbilityLibrary.SHATTER));
        assertEquals(1, loaded.getRunsPlayed());
        assertEquals(2, loaded.getBestBossesDefeated());
        assertEquals(1, loaded.getGauntletsCompleted());
    }

    @Test
    void damagedFileIsBackedUpAndProgressStartsFresh() throws IOException
    {
        final SaveData data;

        Files.writeString(Path.of(FILE_NAME), "embers=lots\nthis is not a save file", StandardCharsets.UTF_8);

        data = saveFile.load();

        assertEquals(0, data.getEmbers());
        assertTrue(Files.exists(Path.of(FILE_NAME + ".bak")));
    }

    @Test
    void negativeEmbersCountAsDamage() throws IOException
    {
        Files.writeString(Path.of(FILE_NAME), "embers=-5\n", StandardCharsets.UTF_8);

        assertEquals(0, saveFile.load().getEmbers());
    }

    @Test
    void unknownKeysAreIgnored() throws IOException
    {
        Files.writeString(Path.of(FILE_NAME), "embers=12\nfuture_setting=on\n", StandardCharsets.UTF_8);

        assertEquals(12, saveFile.load().getEmbers());
    }

    @Test
    void purchaseNeedsEnoughEmbersAndHappensOnce()
    {
        final SaveData data;
        final Unlock   shatter;

        data    = SaveData.createNew();
        shatter = UnlockCatalog.getAll().get(0);

        assertFalse(data.purchase(shatter));

        data.addEmbers(100);
        assertTrue(data.purchase(shatter));
        assertFalse(data.purchase(shatter));
        assertEquals(100 - shatter.getCost(), data.getEmbers());
    }

    private static void deleteFiles() throws IOException
    {
        Files.deleteIfExists(Path.of(FILE_NAME));
        Files.deleteIfExists(Path.of(FILE_NAME + ".bak"));
        Files.deleteIfExists(Path.of(FILE_NAME + ".tmp"));
    }
}
