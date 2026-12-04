package ca.bcit.comp2522.termproject.mygame.progression;

import java.util.ArrayList;
import java.util.List;

import ca.bcit.comp2522.termproject.mygame.combat.StatusEffect;
import ca.bcit.comp2522.termproject.mygame.combat.StatusType;

/**
 * Explains how the pieces of a build work together, for the intermission
 * and summary screens: which synergies are active, and hints for synergy
 * passives that have nothing to work with yet. This helps the player build
 * on purpose instead of picking rewards at random.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class SynergyGuide
{
    private static final String ACTIVE = "✓ ";
    private static final String HINT   = "• ";

    private SynergyGuide()
    {
    }

    /**
     * Describes a run's synergies.
     *
     * @param run the run
     * @return one line per active synergy (starting with a tick) and per hint
     *         (starting with a dot); empty if the build has no synergy pieces
     */
    public static List<String> describe(final RunState run)
    {
        final List<String> lines;
        final boolean      burns;
        final boolean      projectiles;

        lines       = new ArrayList<>();
        burns       = run.getOwnedAbilities().stream().anyMatch(SynergyGuide::burns);
        projectiles = run.getOwnedAbilities().stream().anyMatch(ability -> ability instanceof ProjectileAbility);

        describePair(lines, run.hasPassive(PassiveLibrary.KINDLING), burns,
                     "Kindling: your burns raise your critical chance.",
                     "Kindling needs a burn: look for Flame Wave, Corruption Bolt or Cinder Shot.");
        describePair(lines, run.hasPassive(PassiveLibrary.COMBUSTION), burns,
                     "Combustion: critical hits detonate your burns.",
                     "Combustion needs a burn: look for Flame Wave, Corruption Bolt or Cinder Shot.");
        describePair(lines, run.hasPassive(PassiveLibrary.VOLATILE),
                     projectiles || run.hasPassive(PassiveLibrary.ARC_SURGE),
                     "Volatile Rounds: your projectiles explode.",
                     "Volatile Rounds needs projectiles: Arcane Bolt, Burst Shot or Arc Surge.");

        if(run.hasPassive(PassiveLibrary.ARC_SURGE))
        {
            lines.add(ACTIVE + "Arc Surge: critical hits fire bonus bolts.");
        }

        if(run.hasPassive(PassiveLibrary.ARC_SURGE) && run.hasPassive(PassiveLibrary.VOLATILE))
        {
            lines.add(ACTIVE + "Arc Surge + Volatile Rounds: bolts from crits explode, and explosions can crit.");
        }

        if(run.hasPassive(PassiveLibrary.CHAIN_REACTION))
        {
            lines.add(ACTIVE + "Chain Reaction: explosions can set off more explosions.");
        }

        if(run.hasPassive(PassiveLibrary.MOMENTUM))
        {
            lines.add(ACTIVE + "Momentum: every critical hit shortens your oGCD cooldowns.");
        }

        if(!lines.isEmpty() && run.getStats().getCritChance() < 0.15)
        {
            lines.add(HINT + "Most synergies start from critical hits: Sharpened Focus, Executioner and " +
                      "Overcharge raise your critical chance.");
        }

        return lines;
    }

    /* a passive with its partner is active; a passive without one gets a hint */
    private static void describePair(final List<String> lines,
                                     final boolean      hasPassive,
                                     final boolean      hasPartner,
                                     final String       activeText,
                                     final String       hintText)
    {
        if(!hasPassive)
        {
            return;
        }

        if(hasPartner)
        {
            lines.add(ACTIVE + activeText);
        }
        else
        {
            lines.add(HINT + hintText);
        }
    }

    /* true if the ability's hits set the boss on fire */
    private static boolean burns(final Ability ability)
    {
        final StatusEffect effect;

        effect = ability.createOnHitEffect();

        return effect != null && effect.getType() == StatusType.BURN;
    }
}
