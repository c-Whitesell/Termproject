import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;

/**
 * Short sound effects for game events, made in code instead of loaded from
 * audio files.
 *
 * Each sound is a tone that slides from one pitch to another and fades out.
 * The samples are handed straight to Java's built-in sound system as Clips,
 * which play from memory. Each sound has a few Clips, so it can overlap
 * itself (e.g. two dodges close together).
 *
 * If sound cannot be set up (for example on a computer with no audio
 * device), the reason is printed once and the game carries on silently.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class SoundEffects
{
    private static final float  SAMPLE_RATE     = 22050.0f;
    private static final int    BITS_PER_SAMPLE = 16;
    private static final int    CLIPS_PER_SOUND = 3;
    private static final double MAX_AMPLITUDE   = 32767.0;
    private static final double ATTACK_SECONDS  = 0.005;
    private static final double DECIBELS        = 20.0;

    /*
     * The shape of a sound wave. A sine is soft, a square is buzzy and
     * retro, and noise is a hiss (good for whooshes and impacts).
     */
    private enum Wave
    {
        SINE,
        SQUARE,
        NOISE
    }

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
            clips.put(GameEvent.ABILITY_USED, createClips(Wave.SQUARE, 880.0, 1320.0, 0.07, 0.35));
            clips.put(GameEvent.DODGE, createClips(Wave.NOISE, 0.0, 0.0, 0.14, 0.4));
            clips.put(GameEvent.BOSS_ATTACK, createClips(Wave.SINE, 220.0, 140.0, 0.25, 0.5));
            clips.put(GameEvent.BOSS_HIT, createClips(Wave.SQUARE, 330.0, 260.0, 0.05, 0.25));
            clips.put(GameEvent.PLAYER_HIT, createClips(Wave.SQUARE, 160.0, 70.0, 0.2, 0.6));
            clips.put(GameEvent.BOSS_DEFEATED, createClips(Wave.SINE, 440.0, 1320.0, 0.8, 0.7));
            clips.put(GameEvent.PLAYER_DEFEATED, createClips(Wave.SINE, 440.0, 90.0, 1.0, 0.7));

            setVolume(volume);
            System.out.println("Sound effects are on.");
        }
        catch(final LineUnavailableException | IllegalArgumentException | SecurityException e)
        {
            // thrown when the computer has no usable audio output
            System.out.println("Sound effects are off: " + e.getMessage());
            available = false;
        }
    }

    /**
     * Plays the sound for an event, if there is one, on the first of its
     * Clips that is not already playing.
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

    private static Clip[] createClips(final Wave   wave,
                                      final double startHertz,
                                      final double endHertz,
                                      final double seconds,
                                      final double loudness) throws LineUnavailableException
    {
        final AudioFormat format;
        final byte[]      data;
        final Clip[]      sound;

        // 16-bit signed samples, one channel, least significant byte first
        format = new AudioFormat(SAMPLE_RATE, BITS_PER_SAMPLE, 1, true, false);
        data   = toBytes(synthesize(wave, startHertz, endHertz, seconds, loudness));
        sound  = new Clip[CLIPS_PER_SOUND];

        for(int i = 0; i < CLIPS_PER_SOUND; i++)
        {
            sound[i] = AudioSystem.getClip();
            sound[i].open(format, data, 0, data.length);
        }

        return sound;
    }

    /*
     * Makes the samples: the pitch slides from start to end, the sound
     * rises very quickly and then fades away, which makes it sound like a
     * short "blip" rather than a beep that stops dead.
     */
    private static short[] synthesize(final Wave   wave,
                                      final double startHertz,
                                      final double endHertz,
                                      final double seconds,
                                      final double loudness)
    {
        final short[] samples;
        final Random  noise;
        double        phase;

        samples = new short[(int) (SAMPLE_RATE * seconds)];
        noise   = new Random(1);
        phase   = 0.0;

        for(int i = 0; i < samples.length; i++)
        {
            final double time;
            final double hertz;
            final double envelope;
            final double value;

            time     = i / SAMPLE_RATE;
            hertz    = startHertz + (endHertz - startHertz) * time / seconds;
            phase   += 2.0 * Math.PI * hertz / SAMPLE_RATE;
            envelope = Math.min(1.0, time / ATTACK_SECONDS) * Math.pow(1.0 - time / seconds, 2.0);

            switch(wave)
            {
                case SQUARE:
                    value = Math.signum(Math.sin(phase));
                    break;

                case NOISE:
                    value = noise.nextDouble() * 2.0 - 1.0;
                    break;

                default:
                    value = Math.sin(phase);
                    break;
            }

            samples[i] = (short) (value * envelope * loudness * MAX_AMPLITUDE);
        }

        return samples;
    }

    // each 16-bit sample becomes two bytes, low byte first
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
