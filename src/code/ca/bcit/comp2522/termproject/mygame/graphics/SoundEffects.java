package ca.bcit.comp2522.termproject.mygame.graphics;

import java.util.EnumMap;
import java.util.Map;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;

import ca.bcit.comp2522.termproject.mygame.engine.GameEvent;

/**
 * Plays a short sound effect for each game event.
 *
 * The sounds themselves are made by SoundLibrary. They are handed straight
 * to Java's built-in sound system as Clips, which play from memory. Each
 * sound has a few Clips, so it can overlap itself (e.g. two dodges close
 * together).
 *
 * If sound cannot be set up (for example on a computer with no audio
 * device), the reason is printed once and the game carries on silently.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class SoundEffects
{
    private static final int    BITS_PER_SAMPLE = 16;
    private static final int    CLIPS_PER_SOUND = 3;
    private static final double DECIBELS        = 20.0;

    private final Map<GameEvent, Clip[]> clips;
    private double                       volume;
    private boolean                      available;

    /**
     * Makes every sound. Never fails: if sound is not available, play()
     * simply does nothing.
     *
     * @param volume the starting volume, from 0.0 to 1.0
     */
    public SoundEffects(final double volume)
    {
        this.clips     = new EnumMap<>(GameEvent.class);
        this.volume    = volume;
        this.available = true;

        if(AudioSystem.getMixerInfo().length == 0)
        {
            System.out.println("Sound effects are off: no audio device was found.");
            available = false;
            return;
        }

        try
        {
            for(final GameEvent event : GameEvent.values())
            {
                clips.put(event, createClips(SoundLibrary.samplesFor(event)));
            }

            setVolume(volume);
            System.out.println("Sound effects are on.");
        }
        catch(final LineUnavailableException | IllegalArgumentException | SecurityException e)
        {
            /* thrown when the computer has no usable audio output */
            System.out.println("Sound effects are off: " + e.getMessage());
            available = false;
        }
    }

    /**
     * Plays the sound for an event on the first of its Clips that is not
     * already playing.
     *
     * @param event the event
     */
    public void play(final GameEvent event)
    {
        if(!available || volume <= 0.0 || !clips.containsKey(event))
        {
            return;
        }

        for(final Clip clip : clips.get(event))
        {
            if(!clip.isRunning())
            {
                clip.setFramePosition(0);
                clip.start();
                return;
            }
        }
    }

    /**
     * @param newVolume the new volume, from 0.0 (silent) to 1.0
     */
    public void setVolume(final double newVolume)
    {
        volume = Math.max(0.0, Math.min(1.0, newVolume));

        for(final Clip[] sound : clips.values())
        {
            for(final Clip clip : sound)
            {
                applyVolume(clip);
            }
        }
    }

    /*
     * Clips are made louder or quieter in decibels: a volume of 0.5 is about
     * -6 dB. Not every sound card offers this control, so it is optional.
     */
    private void applyVolume(final Clip clip)
    {
        final FloatControl gain;
        final double       decibels;

        if(volume <= 0.0 || !clip.isControlSupported(FloatControl.Type.MASTER_GAIN))
        {
            return;
        }

        gain     = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        decibels = Math.max(gain.getMinimum(), DECIBELS * Math.log10(volume));
        gain.setValue((float) decibels);
    }

    private static Clip[] createClips(final short[] samples) throws LineUnavailableException
    {
        final AudioFormat format;
        final byte[]      data;
        final Clip[]      sound;

        /* 16-bit signed samples, one channel, least significant byte first */
        format = new AudioFormat(SoundLibrary.SAMPLE_RATE, BITS_PER_SAMPLE, 1, true, false);
        data   = toBytes(samples);
        sound  = new Clip[CLIPS_PER_SOUND];

        for(int i = 0; i < CLIPS_PER_SOUND; i++)
        {
            sound[i] = AudioSystem.getClip();
            sound[i].open(format, data, 0, data.length);
        }

        return sound;
    }

    /* each 16-bit sample becomes two bytes, low byte first */
    private static byte[] toBytes(final short[] samples)
    {
        final byte[] bytes;

        bytes = new byte[samples.length * 2];

        for(int i = 0; i < samples.length; i++)
        {
            bytes[2 * i]     = (byte) samples[i];
            bytes[2 * i + 1] = (byte) (samples[i] >> 8);
        }

        return bytes;
    }
}
