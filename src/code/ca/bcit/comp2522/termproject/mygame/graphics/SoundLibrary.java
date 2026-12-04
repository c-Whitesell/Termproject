package ca.bcit.comp2522.termproject.mygame.graphics;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import ca.bcit.comp2522.termproject.mygame.engine.GameEvent;

/**
 * The recipe for every sound effect, as raw 16-bit samples.
 *
 * A sound is made of one or more tones. Each tone has a wave shape, a pitch
 * that slides from a start to an end frequency, a loudness, and a start
 * time, so tones can play one after another (a chime) or on top of each
 * other (a rumble under a whoosh). The tones are added together into one
 * sound.
 *
 * This class only does the maths; SoundEffects plays the results. Keeping
 * them apart means the recipes can be tested on a computer with no speakers.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class SoundLibrary
{
    /**
     * Samples per second of every sound.
     */
    public static final float SAMPLE_RATE = 22050.0f;

    /**
     * The largest value a 16-bit sample can hold.
     */
    public static final double MAX_AMPLITUDE = 32767.0;

    /* how quickly a tone reaches full loudness, unless it says otherwise */
    private static final double QUICK_ATTACK = 0.005;

    /*
     * The shape of a sound wave: a sine is soft and pure, a triangle a bit
     * brighter, a square buzzy and retro, a saw harsh and bright, and noise
     * is a hiss (good for whooshes and crashes).
     */
    private enum Wave
    {
        SINE,
        TRIANGLE,
        SQUARE,
        SAW,
        NOISE
    }

    private SoundLibrary()
    {
    }

    /**
     * Builds the sound for an event.
     *
     * @param event the event
     * @return the samples, ready to play at SAMPLE_RATE
     */
    public static short[] samplesFor(final GameEvent event)
    {
        return mix(recipeFor(event));
    }

    /* every sound as a list of tones */
    private static List<Tone> recipeFor(final GameEvent event)
    {
        final List<Tone> tones;

        tones = new ArrayList<>();

        switch(event)
        {
            case ABILITY_ZAP:
                /* a quick falling "pew" */
                tones.add(new Tone(Wave.SQUARE, 0.0, 0.09, 1400.0, 600.0, 0.3));
                break;

            case ABILITY_SLASH:
                /* a sharp swoosh: a hiss that swells and fades, with a low edge */
                tones.add(new Tone(Wave.NOISE, 0.0, 0.16, 0.0, 0.0, 0.35).withAttack(0.05));
                tones.add(new Tone(Wave.TRIANGLE, 0.0, 0.12, 500.0, 180.0, 0.25));
                break;

            case ABILITY_BEAM:
                /* a buzzing beam that rises in pitch */
                tones.add(new Tone(Wave.SAW, 0.0, 0.2, 260.0, 900.0, 0.22));
                tones.add(new Tone(Wave.SINE, 0.0, 0.2, 520.0, 1800.0, 0.15));
                break;

            case ABILITY_VOLLEY:
                /* three fast "pew"s in a row */
                for(int i = 0; i < 3; i++)
                {
                    tones.add(new Tone(Wave.SQUARE, i * 0.05, 0.06, 1200.0 - i * 150.0, 700.0 - i * 100.0, 0.24));
                }
                break;

            case ABILITY_SHIELD:
                /* a soft shimmering chord */
                tones.add(new Tone(Wave.SINE, 0.0, 0.4, 523.0, 523.0, 0.25).withAttack(0.04));
                tones.add(new Tone(Wave.SINE, 0.03, 0.37, 784.0, 790.0, 0.2).withAttack(0.04));
                tones.add(new Tone(Wave.TRIANGLE, 0.06, 0.3, 1568.0, 1580.0, 0.08).withAttack(0.04));
                break;

            case ABILITY_FIRE:
                /* a low rumble under a rushing whoosh */
                tones.add(new Tone(Wave.NOISE, 0.0, 0.32, 0.0, 0.0, 0.3).withAttack(0.08));
                tones.add(new Tone(Wave.SAW, 0.0, 0.3, 110.0, 70.0, 0.25).withAttack(0.03));
                break;

            case ABILITY_HEAL:
                /* a rising three-note chime */
                tones.add(new Tone(Wave.SINE, 0.0, 0.25, 523.0, 523.0, 0.3));
                tones.add(new Tone(Wave.SINE, 0.08, 0.25, 659.0, 659.0, 0.3));
                tones.add(new Tone(Wave.SINE, 0.16, 0.35, 784.0, 784.0, 0.3));
                break;

            case ABILITY_SHATTER:
                /* a crunchy crash with a deep drop */
                tones.add(new Tone(Wave.NOISE, 0.0, 0.3, 0.0, 0.0, 0.4));
                tones.add(new Tone(Wave.SQUARE, 0.0, 0.3, 140.0, 40.0, 0.3));
                break;

            case ABILITY_BLINK:
                /* a fast upward "bwip" */
                tones.add(new Tone(Wave.SINE, 0.0, 0.09, 350.0, 1700.0, 0.35));
                tones.add(new Tone(Wave.TRIANGLE, 0.04, 0.06, 1700.0, 2400.0, 0.12));
                break;

            case DODGE:
                tones.add(new Tone(Wave.NOISE, 0.0, 0.14, 0.0, 0.0, 0.4));
                break;

            case BOSS_ATTACK:
                tones.add(new Tone(Wave.SINE, 0.0, 0.25, 220.0, 140.0, 0.5));
                break;

            case BOSS_HIT:
                tones.add(new Tone(Wave.SQUARE, 0.0, 0.05, 330.0, 260.0, 0.25));
                break;

            case PLAYER_HIT:
                tones.add(new Tone(Wave.SQUARE, 0.0, 0.2, 160.0, 70.0, 0.6));
                break;

            case BOSS_DEFEATED:
                tones.add(new Tone(Wave.SINE, 0.0, 0.8, 440.0, 1320.0, 0.7));
                break;

            case PLAYER_DEFEATED:
                tones.add(new Tone(Wave.SINE, 0.0, 1.0, 440.0, 90.0, 0.7));
                break;

            default:
                /* a plain blip for any ability without a sound of its own */
                tones.add(new Tone(Wave.SQUARE, 0.0, 0.07, 880.0, 1320.0, 0.35));
                break;
        }

        return tones;
    }

    /* adds the tones together, kept within the range a sample can hold */
    private static short[] mix(final List<Tone> tones)
    {
        final double[] sum;
        final short[]  samples;
        double         longest;

        longest = 0.0;

        for(final Tone tone : tones)
        {
            longest = Math.max(longest, tone.start + tone.duration);
        }

        sum = new double[(int) (SAMPLE_RATE * longest)];

        for(final Tone tone : tones)
        {
            tone.addTo(sum);
        }

        samples = new short[sum.length];

        for(int i = 0; i < sum.length; i++)
        {
            samples[i] = (short) (Math.max(-1.0, Math.min(1.0, sum[i])) * MAX_AMPLITUDE);
        }

        return samples;
    }

    /*
     * One tone: a wave whose pitch slides from start to end while it rises
     * quickly to full loudness and then fades away, so it sounds like a
     * short note rather than a beep that stops dead.
     */
    private static final class Tone
    {
        private final Wave   wave;
        private final double start;
        private final double duration;
        private final double startHertz;
        private final double endHertz;
        private final double loudness;
        private final double attack;

        Tone(final Wave   wave,
             final double start,
             final double duration,
             final double startHertz,
             final double endHertz,
             final double loudness)
        {
            this(wave, start, duration, startHertz, endHertz, loudness, QUICK_ATTACK);
        }

        private Tone(final Wave   wave,
                     final double start,
                     final double duration,
                     final double startHertz,
                     final double endHertz,
                     final double loudness,
                     final double attack)
        {
            this.wave       = wave;
            this.start      = start;
            this.duration   = duration;
            this.startHertz = startHertz;
            this.endHertz   = endHertz;
            this.loudness   = loudness;
            this.attack     = attack;
        }

        /* a copy that swells in more slowly (for whooshes and soft chords) */
        Tone withAttack(final double seconds)
        {
            return new Tone(wave, start, duration, startHertz, endHertz, loudness, seconds);
        }

        void addTo(final double[] sum)
        {
            final int    first;
            final int    count;
            final Random noise;
            double       phase;

            first = (int) (SAMPLE_RATE * start);
            count = (int) (SAMPLE_RATE * duration);
            noise = new Random(first + count);
            phase = 0.0;

            for(int i = 0; i < count && first + i < sum.length; i++)
            {
                final double time;
                final double hertz;
                final double envelope;

                time     = i / SAMPLE_RATE;
                hertz    = startHertz + (endHertz - startHertz) * time / duration;
                phase   += hertz / SAMPLE_RATE;
                envelope = Math.min(1.0, time / attack) * Math.pow(1.0 - time / duration, 2.0);

                sum[first + i] += waveValue(phase, noise) * envelope * loudness;
            }
        }

        /* the wave's height at a point in its cycle (phase counts whole cycles) */
        private double waveValue(final double phase,
                                 final Random noise)
        {
            final double cycle;

            cycle = phase - Math.floor(phase);

            switch(wave)
            {
                case SQUARE:
                    return cycle < 0.5 ? 1.0 : -1.0;

                case SAW:
                    return 2.0 * cycle - 1.0;

                case TRIANGLE:
                    return 1.0 - 4.0 * Math.abs(cycle - 0.5);

                case NOISE:
                    return noise.nextDouble() * 2.0 - 1.0;

                default:
                    return Math.sin(2.0 * Math.PI * cycle);
            }
        }
    }
}
