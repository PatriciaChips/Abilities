package org.pat.abilities.Objects.Abilities;

import io.papermc.paper.event.player.AsyncChatCommandDecorateEvent;
import org.bukkit.*;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.SplashPotion;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.pat.abilities.Listeners.AbilityListeners.AlchemistCrossbow;
import org.pat.abilities.Objects.AbilityUtil;
import org.pat.abilities.Objects.InterfaceActions;
import org.pat.pattyEssentialsV3.Utils;

import java.util.ArrayList;
import java.util.List;

import static org.pat.abilities.Listeners.AbilityListeners.AlchemistCrossbow.secondaryChargeEffect;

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
        secondaryChargeEffect = new BukkitRunnable() {
            int radius = 3;
            @Override
            public void run() {
                playCircleEffect(p,p.getLocation().clone().add(0,0.5,0),radius,Color.WHITE,true);
                radius-=1;
                if (radius <= 0) {
                    cancel();
                }
            }
        }.runTaskTimer(Utils.plugin,0,2);
    }

    @Override
    default void cancelPrimaryCharge(Player p, AbilityUtil ability) {
    }

    @Override
    default void cancelSecondaryCharge(Player p, AbilityUtil ability) {
        secondaryChargeEffect.cancel();
    }

    @Override
    default void runPrimary(Player p, AbilityUtil ability) {
        p.sendMessage(abilityName + " primary activated!");
    }


    @Override
    default void runSecondary(Player p, AbilityUtil ability) {
        secondaryChargeEffect.cancel();
        p.getWorld().playSound(p.getLocation(),Sound.ENTITY_ZOMBIE_VILLAGER_CURE,0.5f,1.1f);
        List<PotionEffect> debuffsToAfflict = new ArrayList<>();
        for (PotionEffectType potionEffectType : Alchemist.NEGATIVE_EFFECTS) {
            if (p.hasPotionEffect(potionEffectType)) {
                p.removePotionEffect(potionEffectType);
                debuffsToAfflict.add(p.getPotionEffect(potionEffectType));
            }
        }
        Location effectLocation = p.getLocation().clone().add(0,0.7,0);
        Color color = Color.WHITE;
        PotionMeta potionMeta = null;
        boolean instant = false;
        for (int i = 9; i < 36; i++) {
            if (p.getInventory().getItem(i) == null) continue;
            if (p.getInventory().getItem(i).getType().equals(Material.TIPPED_ARROW)) {
                PotionMeta meta = (PotionMeta) p.getInventory().getItem(i).getItemMeta();
                List<PotionEffect> updatedEffects = new ArrayList<>();
                for (int y = 0; y < meta.getAllEffects().size(); y++) {

                    PotionEffect oldPotionEffect = meta.getAllEffects().get(y);
                    if (Alchemist.NEGATIVE_EFFECTS.contains(oldPotionEffect.getType())) {
                        updatedEffects.add(new PotionEffect(oldPotionEffect.getType(), oldPotionEffect.getDuration() / 4, oldPotionEffect.getAmplifier()));
                    } else {
                        updatedEffects.add(new PotionEffect(oldPotionEffect.getType(), oldPotionEffect.getDuration(), oldPotionEffect.getAmplifier()));
                    }
                }
                meta.clearCustomEffects();
                for (PotionEffect potionEffect : updatedEffects) {
                    meta.addCustomEffect(potionEffect,false);
                }
                potionMeta = meta;
                color = meta.getBasePotionType().getEffectType().getColor();
                if (meta.getBasePotionType().equals(PotionType.HEALING) || meta.getBasePotionType().equals(PotionType.STRONG_HEALING) || meta.getBasePotionType().equals(PotionType.HARMING) || meta.getBasePotionType().equals(PotionType.STRONG_HARMING)) {
                    instant = true;
                }
                break;
            }
        }

        Color finalColor = color;
        boolean finalInstant = instant;
        PotionMeta finalPotionMeta = potionMeta;
        new BukkitRunnable() {
            int maxRadius = 9;
            int radius = 1;
            @Override
            public void run() {
                playCircleEffect(p,effectLocation,radius,finalColor, finalInstant);
                radius++;
                for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                    if (onlinePlayer == p) continue;
                    if (onlinePlayer.getGameMode() != GameMode.SURVIVAL) continue;
                    if (onlinePlayer.getLocation().distance(effectLocation) <= radius) {
                        for (PotionEffect potionEffect : debuffsToAfflict) {
                            onlinePlayer.addPotionEffect(potionEffect);
                        }
                        if (radius == 9) {
                            SplashPotion SplashPotion = (SplashPotion) p.getWorld().spawnEntity(onlinePlayer.getLocation(), EntityType.SPLASH_POTION);
                            SplashPotion.setPotionMeta(finalPotionMeta);
                            SplashPotion.splash();
                        }
                    }
                }
                if (radius >= maxRadius) {
                    cancel();
                }
            }
        }.runTaskTimer(Utils.plugin,0,1);
    }

    @Override
    default boolean tickShiftPassive(Player p, AbilityUtil ability) {
        return true;
    }

    @Override
    default boolean tickPassive(Player p, AbilityUtil ability) {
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

     static void playCircleEffect(Player player, Location loc, double radius, Color color, boolean instant) {
        for (double angle = 0; angle < 2 * Math.PI; angle += Math.PI / 36) {
            final double x = radius * Math.cos(angle);
            final double z = radius * Math.sin(angle);

            loc.add(x, 0, z);
            // Spawn the particle at Location loc.
            loc.getWorld().spawnParticle(instant ? Particle.INSTANT_EFFECT : Particle.EFFECT,loc,1,0.01,0.01,0.01,0,new Particle.Spell(color,2));
            loc.subtract(x, 0, z);


        }
    }
}