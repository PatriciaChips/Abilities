package org.pat.abilities.Objects.Abilities;

import io.papermc.paper.event.player.AsyncChatCommandDecorateEvent;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.pat.abilities.Listeners.AbilityListeners.AlchemistCrossbow;
import org.pat.abilities.Objects.AbilityUtil;
import org.pat.abilities.Objects.InterfaceActions;
import org.pat.pattyEssentialsV3.Utils;

import java.util.ArrayList;
import java.util.List;

public interface Alchemist extends InterfaceActions {

    /**
     * To create a new ability copy this class and edit this methods; DO NOT RENAME THEM
     * Then you need to create a enum variable
     *
     * Remove the functions for running either shift or passive this tells the plugin it doesn't have one of the other
     * They MUST return true if you do want to use them
     */

    /**
     * You do not need the run or cancel method if you do not have an itemUseAnimation as part of either your primary or secondary
     *
     * The cancel primary charge is a method that runs as its canceled which can be used to cancel any sounds for example
     * more commonly though you will need to check if the player is still charging for each action in the charge function and return if they are no longer charging either ability
     */

    String abilityName = "alchemist";

    @Override
    default void runPrimaryCharge(Player p, AbilityUtil ability) {

    }

    @Override
    default void runSecondaryCharge(Player p, AbilityUtil ability) {
    }

    @Override
    default void cancelPrimaryCharge(Player p, AbilityUtil ability) {
    }

    @Override
    default void cancelSecondaryCharge(Player p, AbilityUtil ability) {
    }

    @Override
    default void runPrimary(Player p, AbilityUtil ability) {
        p.sendMessage(abilityName + " primary activated!");
    }


    @Override
    default void runSecondary(Player p, AbilityUtil ability) {
        AlchemistCrossbow.empowered.put(p,true);
        List<PotionEffect> effectsToRemove = new ArrayList<>();
        for (PotionEffect effects : p.getActivePotionEffects()) {
            if (NEGATIVE_EFFECTS.contains(effects.getType())) {
                effectsToRemove.add(effects);
            }
        }
        p.getActivePotionEffects().removeAll(effectsToRemove);
        p.playSound(p.getLocation(),Sound.ENTITY_VILLAGER_WORK_CLERIC,1,1);
        double RADIUS = 0.7;
        int POINTS = 32;
        int TOTAL_ROTATIONS = 1;
        int ROTATION_TICKS = 16;
        Location effectLocation = p.getLocation().clone().add(0,0.1,0);
        BukkitTask task = new BukkitRunnable() {

            int tick = 0;

            @Override
            public void run() {

                if (!p.isOnline() || tick >= ROTATION_TICKS * TOTAL_ROTATIONS) {
                    cancel();
                    return;
                }

                Location center = effectLocation;

                // Two complete rotations
                double rotation = (2 * Math.PI * tick) / ROTATION_TICKS;

                for (int i = 0; i < POINTS; i++) {

                    double angle = rotation +
                            (2 * Math.PI * i / POINTS);

                    double x = Math.cos(angle) * RADIUS;
                    double z = Math.sin(angle) * RADIUS;

                    Location particleLocation = center.clone()
                            .add(x, 0, z);

                    // Cycling rainbow potion particles
                    float hue = (float) (
                            ((double) i / POINTS + (double) tick / 160) % 1.0
                    );

                    int rgb = java.awt.Color.HSBtoRGB(hue, 1.0f, 1.0f);

                    Color color = Color.fromRGB(
                            (rgb >> 16) & 0xFF,
                            (rgb >> 8) & 0xFF,
                            rgb & 0xFF
                    );

                    p.getWorld().spawnParticle(
                            Particle.ENTITY_EFFECT,
                            particleLocation,
                            1,
                            0.01,
                            0.01,
                            0.01,
                            0,color
                    );
                }

                tick++;
            }

        }.runTaskTimer(Utils.plugin, 0L, 1L);
    }

    @Override
    default boolean tickShiftPassive(Player p, AbilityUtil ability) {
        return true;
    }

    @Override
    default boolean tickPassive(Player p, AbilityUtil ability) {
        if (AlchemistCrossbow.empowered.get(p)) {
            p.sendActionBar(ChatColor.GOLD + "EMPOWERED!");
        }
        return true;
    }

    @Override
    default void selectAbility(Player p, AbilityUtil ability) {
        AlchemistCrossbow.empowered.put(p,false);
    }

    @Override
    default void unselectAbility(Player p, AbilityUtil ability) {
    }

     static List<PotionEffectType> NEGATIVE_EFFECTS = new ArrayList<>() {{
        add(PotionEffectType.POISON);
        add(PotionEffectType.WEAKNESS);
        add(PotionEffectType.SLOWNESS);
        add(PotionEffectType.SLOW_FALLING);
        add(PotionEffectType.WITHER);
        add(PotionEffectType.OOZING);
        add(PotionEffectType.WIND_CHARGED);
        add(PotionEffectType.INFESTED);
        add(PotionEffectType.WEAVING);
    }};
}
