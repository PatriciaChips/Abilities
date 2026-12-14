package org.pat.abilities.Listeners.AbilityListeners;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.pat.abilities.Objects.Abilities.Alchemist;
import org.pat.abilities.Objects.AbilityUtil;
import org.pat.abilities.TilsU;
import org.pat.pattyEssentialsV3.Utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class AlchemistCrossbow implements Listener {
    public static BukkitTask secondaryChargeEffect = null;
    public static HashMap<Player,Boolean> empowered = new HashMap<>();
    private static List<PotionEffectType> NEGATIVE_EFFECTS = new ArrayList<>() {{
       add(PotionEffectType.POISON);
       add(PotionEffectType.WEAKNESS);
       add(PotionEffectType.SLOWNESS);
       add(PotionEffectType.SLOW_FALLING);
       add(PotionEffectType.WITHER);
       add(PotionEffectType.RESISTANCE);
       add(PotionEffectType.OOZING);
       add(PotionEffectType.WIND_CHARGED);
       add(PotionEffectType.INFESTED);
       add(PotionEffectType.WEAVING);
       add(PotionEffectType.JUMP_BOOST);
       add(PotionEffectType.STRENGTH);
    }};
    @EventHandler
    public void firePotion (ProjectileLaunchEvent e) {
        if (e.getEntity().getShooter() instanceof Player p) {
            if (TilsU.getSelectedAbility(p).equals(AbilityUtil.alchemist)) {
                if (e.getEntity() instanceof AbstractArrow arrow) {
                    if (!arrow.isShotFromCrossbow()) return;
                    if (!arrow.getItemStack().getType().equals(Material.TIPPED_ARROW)) return;
                    
                    PotionMeta meta = (PotionMeta) arrow.getItemStack().getItemMeta();
                    List<PotionEffect> updatedEffects = new ArrayList<>();
                    for (int i = 0; i < meta.getAllEffects().size(); i++) {

                        PotionEffect oldPotionEffect = meta.getAllEffects().get(i);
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

                    if (p.getInventory().getItemInMainHand().getEnchantments().containsKey(Enchantment.MULTISHOT)) {

                        // going through player's inventory from top left corner and adding all unique arrows to a list.
                        // doing this because we're trying to shoot 3 different kinds of potions if the player has enough for it.
                        ItemStack arrowToAdd = null;
                        List<ItemStack> tippedArrows = new ArrayList<>();
                        tippedArrows.add(arrow.getItemStack());
                        for (int i = 9; i < 36; i++) {
                            if (p.getInventory().getItem(i) == null) continue;
                            if (p.getInventory().getItem(i).getType().equals(Material.TIPPED_ARROW)) {
                                for (ItemStack tippedArrow : tippedArrows) {
                                    PotionMeta newPotionMeta = (PotionMeta) p.getInventory().getItem(i).getItemMeta();
                                    if (((PotionMeta) tippedArrow.getItemMeta()).getBasePotionType().equals(newPotionMeta.getBasePotionType())) {
                                        arrowToAdd = null;
                                    } else {
                                        arrowToAdd = (p.getInventory().getItem(i));

                                    }
                                }
                                if (arrowToAdd != null) {
                                    tippedArrows.add(arrowToAdd);
                                    if (tippedArrows.size() >= 3) break;
                                }
                            }
                        }
                        if (tippedArrows.size() < 3) {
                            for (int i = 0; i < 4-tippedArrows.size(); i++) {
                                tippedArrows.add(arrow.getItemStack());
                            }
                        }
                        // go through all saved arrows for multishot and nerf the effects if they're debuffs.
                        for (ItemStack arrows : tippedArrows) {
                            updatedEffects.clear();
                            PotionMeta tippedMeta = (PotionMeta) arrows.getItemMeta();
                            for (int i = 0; i < tippedMeta.getAllEffects().size(); i++) {

                                PotionEffect oldPotionEffect = tippedMeta.getAllEffects().get(i);
                                if (Alchemist.NEGATIVE_EFFECTS.contains(oldPotionEffect.getType())) {
                                    updatedEffects.add(new PotionEffect(oldPotionEffect.getType(), oldPotionEffect.getDuration() / 4, oldPotionEffect.getAmplifier()));
                                } else {
                                    updatedEffects.add(new PotionEffect(oldPotionEffect.getType(), oldPotionEffect.getDuration(), oldPotionEffect.getAmplifier()));
                                }
                            }
                            tippedMeta.clearCustomEffects();
                            for (PotionEffect potionEffect : updatedEffects) {
                                tippedMeta.addCustomEffect(potionEffect,false);
                            }
                        }
                        // spawning the potions with updated meta for multishot
                        SplashPotion splashPotion = (SplashPotion) e.getEntity().getWorld().spawnEntity(e.getEntity().getLocation(), EntityType.SPLASH_POTION);
                        splashPotion.setPotionMeta(((PotionMeta) tippedArrows.get(0).getItemMeta()));
                        splashPotion.getLocation().setDirection(arrow.getLocation().getDirection());
                        splashPotion.setVelocity(arrow.getVelocity().rotateAroundY(Math.toRadians(-15)));
                        splashPotion.setShooter(p);
                        // the only thing that actually influences the direction for projectiles is the velocity.
                        SplashPotion splashPotion2 = (SplashPotion) e.getEntity().getWorld().spawnEntity(e.getEntity().getLocation(), EntityType.SPLASH_POTION);
                        splashPotion2.setPotionMeta(((PotionMeta) tippedArrows.get(1).getItemMeta()));
                        splashPotion2.getLocation().setDirection(arrow.getLocation().getDirection().rotateAroundY(Math.toRadians(-45)));
                        splashPotion2.setVelocity(arrow.getVelocity());
                        splashPotion2.setShooter(p);

                        SplashPotion splashPotion3 = (SplashPotion) e.getEntity().getWorld().spawnEntity(e.getEntity().getLocation(), EntityType.SPLASH_POTION);
                        splashPotion3.setPotionMeta(((PotionMeta) tippedArrows.get(2).getItemMeta()));
                        splashPotion3.getLocation().setDirection(arrow.getLocation().getDirection().rotateAroundY(Math.toRadians(45)));
                        splashPotion3.setVelocity(arrow.getVelocity().rotateAroundY(Math.toRadians(15)));
                        splashPotion3.setShooter(p);
                        arrow.remove();

                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                if (!splashPotion3.isDead()) {
                                    splashPotion3.getWorld().spawnParticle(Particle.CRIT, splashPotion3.getLocation(), 1,0.01,0.01,0.01,0);
                                } else {
                                    cancel();
                                }

                            }
                        }.runTaskTimer(Utils.plugin,0,1);
                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                if (!splashPotion2.isDead()) {
                                    splashPotion2.getWorld().spawnParticle(Particle.CRIT, splashPotion2.getLocation(), 1,0.01,0.01,0.01,0);
                                } else {
                                    cancel();
                                }

                            }
                        }.runTaskTimer(Utils.plugin,0,1);
                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                if (!splashPotion.isDead()) {
                                    splashPotion.getWorld().spawnParticle(Particle.CRIT, splashPotion.getLocation(), 1,0.01,0.01,0.01,0);
                                } else {
                                    cancel();
                                }

                            }
                        }.runTaskTimer(Utils.plugin,0,1);
                    } else {


                        SplashPotion splashPotion = (SplashPotion) e.getEntity().getWorld().spawnEntity(e.getEntity().getLocation(), EntityType.SPLASH_POTION);
                        splashPotion.setPotionMeta(meta);
                        splashPotion.getLocation().setDirection(arrow.getLocation().getDirection());
                        splashPotion.setVelocity(arrow.getVelocity());
                        splashPotion.setShooter(p);

                        if (p.getInventory().getItemInMainHand().getEnchantments().containsKey(Enchantment.PIERCING)) {
                            splashPotion.setMetadata("pat", new FixedMetadataValue(Utils.plugin, "piercing"));
                        }


                        arrow.remove();

                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                if (!splashPotion.isDead()) {
                                    splashPotion.getWorld().spawnParticle(Particle.CRIT, splashPotion.getLocation(), 1,0.01,0.01,0.01,0);
                                } else {
                                    cancel();
                                }

                            }
                        }.runTaskTimer(Utils.plugin,0,1);
                    }
                }
            }
        }
    }


    @EventHandler
    public void potionHitCart (ProjectileHitEvent e) {
        if (e.getEntity() instanceof SplashPotion splashPotion) {
            if (splashPotion.getShooter() instanceof Player p && TilsU.getSelectedAbility(p).equals(AbilityUtil.alchemist)) {
                if (e.getHitEntity() == null) return;
                if (e.getHitEntity() instanceof ExplosiveMinecart cart) {
                    if (splashPotion.getFireTicks() > 0) {
                        LingeringPotion lingeringPotion = (LingeringPotion) cart.getWorld().spawnEntity(cart.getLocation(),EntityType.LINGERING_POTION);
                        lingeringPotion.setPotionMeta(splashPotion.getPotionMeta());
                        lingeringPotion.splash();
                        cart.explode(2.5);
                    }
                }
            }
        }
    }

    @EventHandler
    public void potionPierceEntity (ProjectileHitEvent e) {
        if (e.getEntity() instanceof SplashPotion splashPotion) {
            if (splashPotion.getShooter() instanceof Player p && TilsU.getSelectedAbility(p).equals(AbilityUtil.alchemist)) {
                if (e.getHitEntity() == null) return;
                if (e.getHitEntity() instanceof Player hitPlayer) {
                    p.playSound(p, Sound.ENTITY_ARROW_HIT_PLAYER,1,1);
                    hitPlayer.damage(3, DamageSource.builder(DamageType.ARROW).build());
                }
                if (e.getHitEntity() instanceof ExplosiveMinecart) return;
                if (splashPotion.hasMetadata("pat")) {
                    e.setCancelled(true);
                    SplashPotion SplashPotion = (SplashPotion) e.getHitEntity().getWorld().spawnEntity(e.getHitEntity().getLocation(), EntityType.SPLASH_POTION);
                    SplashPotion.setPotionMeta(splashPotion.getPotionMeta());
                    SplashPotion.splash();
                }
            }
        }
    }
}
