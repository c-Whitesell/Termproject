import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

import javax.sound.sampled.AudioSystem;

import javafx.scene.media.AudioClip;

/**
 * Short sound effects for game events, made in code instead of loaded from
 * audio files.
 *
 * Each sound is a tone that slides from one pitch to another and fades out.
 * The samples are written as a small WAV file in the temporary folder, which
 * JavaFX's AudioClip can then play. If sound cannot be set up (for example
 * on a computer with no audio device), the game prints one message and
 * carries on silently. The audio device is checked first because JavaFX
 * only discovers a missing device later, while playing, on a thread of its
 * own where the game cannot catch the error.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class SoundEffects
{
    private static final int    SAMPLE_RATE      = 22050;
    private static final int    BYTES_PER_SAMPLE = 2;
    private static final int    WAV_HEADER_SIZE  = 44;
    private static final double MAX_AMPLITUDE    = 32767.0;
    private static final double ATTACK_SECONDS   = 0.005;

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

    private final Map<GameEvent, AudioClip> clips;
    private double                          volume;
    private boolean                         available;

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
            clips.put(GameEvent.ABILITY_USED, createClip(Wave.SQUARE, 880.0, 1320.0, 0.07, 0.25));
            clips.put(GameEvent.DODGE, createClip(Wave.NOISE, 0.0, 0.0, 0.14, 0.3));
            clips.put(GameEvent.BOSS_ATTACK, createClip(Wave.SINE, 220.0, 140.0, 0.25, 0.35));
            clips.put(GameEvent.BOSS_HIT, createClip(Wave.SQUARE, 330.0, 260.0, 0.05, 0.15));
            clips.put(GameEvent.PLAYER_HIT, createClip(Wave.SQUARE, 160.0, 70.0, 0.2, 0.45));
            clips.put(GameEvent.BOSS_DEFEATED, createClip(Wave.SINE, 440.0, 1320.0, 0.8, 0.5));
            clips.put(GameEvent.PLAYER_DEFEATED, createClip(Wave.SINE, 440.0, 90.0, 1.0, 0.5));
        }
        catch(final IOException | RuntimeException e)
        {
            // AudioClip throws a RuntimeException (MediaException) when there is no sound support
            System.out.println("Sound effects are off: " + e.getMessage());
            available = false;
        }
    }

    /**
     * Plays the sound for an event, if there is one.
     *
     * @param event the event
     */
    public void play(final GameEvent event)
    {
        final AudioClip clip;

        clip = clips.get(event);

        if(available && clip != null && volume > 0.0)
        {
            clip.play(volume);
        }
    }

    /**
     * @param volume the new volume, from 0.0 (silent) to 1.0
     */
    public void setVolume(final double volume)
    {
        this.volume = Math.max(0.0, Math.min(1.0, volume));
    }

    // builds the samples, saves them as a temporary WAV file and loads it
    private static AudioClip createClip(final Wave   wave,
                                        final double startHertz,
                                        final double endHertz,
                                        final double seconds,
                                        final double loudness) throws IOException
    {
        final Path file;

        file = Files.createTempFile("mygame-sound-", ".wav");
        file.toFile().deleteOnExit();
        Files.write(file, toWav(synthesize(wave, startHertz, endHertz, seconds, loudness)));

        return new AudioClip(file.toUri().toString());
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

            time     = (double) i / SAMPLE_RATE;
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

    // a standard 16-bit mono PCM WAV file: a 44-byte header, then the samples
    private static byte[] toWav(final short[] samples)
    {
        final int        dataSize;
        final ByteBuffer buffer;

        dataSize = samples.length * BYTES_PER_SAMPLE;
        buffer   = ByteBuffer.allocate(WAV_HEADER_SIZE + dataSize).order(ByteOrder.LITTLE_ENDIAN);

        buffer.put("RIFF".getBytes()).putInt(WAV_HEADER_SIZE - 8 + dataSize).put("WAVE".getBytes());
        buffer.put("fmt ".getBytes()).putInt(16).putShort((short) 1).putShort((short) 1);
        buffer.putInt(SAMPLE_RATE).putInt(SAMPLE_RATE * BYTES_PER_SAMPLE);
        buffer.putShort((short) BYTES_PER_SAMPLE).putShort((short) (BYTES_PER_SAMPLE * 8));
        buffer.put("data".getBytes()).putInt(dataSize);

        for(final short sample : samples)
        {
            buffer.putShort(sample);
        }

        return buffer.array();
    }
}
