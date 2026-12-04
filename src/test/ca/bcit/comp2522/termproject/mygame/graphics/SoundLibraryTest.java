package ca.bcit.comp2522.termproject.mygame.graphics;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import ca.bcit.comp2522.termproject.mygame.engine.GameEvent;
import ca.bcit.comp2522.termproject.mygame.progression.AbilityLibrary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the sound recipes without playing them, so it works on a computer
 * with no speakers: every event has a sound that can be heard but does not
 * distort, and every ability sounds different.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class SoundLibraryTest
{
    /* a sound quieter than this share of full volume would be hard to hear */
    private static final double MIN_PEAK_SHARE    = 0.1;
    /* a sound longer than this would drag on after short actions */
    private static final double MAX_SECONDS       = 1.2;
    /* samples stuck at full volume mean the tones were added up too loudly */
    private static final double MAX_CLIPPED_SHARE = 0.01;

    @Test
    void everyEventHasAnAudibleShortSound()
    {
        for(final GameEvent event : GameEvent.values())
        {
            final short[] samples;

            samples = SoundLibrary.samplesFor(event);

            assertTrue(samples.length > 0, event + " has no sound");
            assertTrue(samples.length <= SoundLibrary.SAMPLE_RATE * MAX_SECONDS, event + " is too long");
            assertTrue(peak(samples) >= SoundLibrary.MAX_AMPLITUDE * MIN_PEAK_SHARE, event + " is too quiet");
        }
    }

    @Test
    void layeredSoundsDoNotDistort()
    {
        for(final GameEvent event : GameEvent.values())
        {
            final short[] samples;
            int           clipped;

            samples = SoundLibrary.samplesFor(event);
            clipped = 0;

            for(final short sample : samples)
            {
                if(Math.abs(sample) >= SoundLibrary.MAX_AMPLITUDE)
                {
                    clipped++;
                }
            }

            assertTrue(clipped <= samples.length * MAX_CLIPPED_SHARE, event + " distorts");
        }
    }

    @Test
    void everyAbilityHasItsOwnSound()
    {
        final Set<GameEvent> events;

        events = new HashSet<>();

        for(final String id : AbilityLibrary.getAllIds())
        {
            final GameEvent event;

            event = AbilityLibrary.create(id).getUseEvent();

            assertNotEquals(GameEvent.ABILITY_USED, event, id + " uses the plain sound");
            events.add(event);
        }

        assertEquals(AbilityLibrary.getAllIds().size(), events.size());
    }

    @Test
    void abilitySoundsAreNotCopiesOfEachOther()
    {
        for(final String first : AbilityLibrary.getAllIds())
        {
            for(final String second : AbilityLibrary.getAllIds())
            {
                if(!first.equals(second))
                {
                    assertFalse(Arrays.equals(SoundLibrary.samplesFor(AbilityLibrary.create(first).getUseEvent()),
                                              SoundLibrary.samplesFor(AbilityLibrary.create(second).getUseEvent())),
                                first + " and " + second + " sound the same");
                }
            }
        }
    }

    private static int peak(final short[] samples)
    {
        int highest;

        highest = 0;

        for(final short sample : samples)
        {
            highest = Math.max(highest, Math.abs(sample));
        }

        return highest;
    }
}
