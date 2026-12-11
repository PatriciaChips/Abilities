package org.pat.abilities.Objects.Abilities;

import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.joml.Matrix4f;
import org.pat.abilities.Objects.AbilityUtil;
import org.pat.abilities.Objects.InterfaceActions;
import org.pat.abilities.TilsU;
import org.pat.pattyEssentialsV3.Utils;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public interface Frozone extends InterfaceActions {

    /**
     * To create a new ability copy this class and edit this methods; DO NOT RENAME THEM
     * Then you need to create a enum variable
     *
     * Remove the functions for running either shift or passive this tells the plugin it doesn't have one of the other
     * They MUST return true if you do want to use them
     */

    /**
     * You do not need the run or cancel method if you do not have an itemUseAnimation as part of either your primary or secondary
     * <p>
     * The cancel primary charge is a method that runs as its canceled which can be used to cancel any sounds for example
     * more commonly though you will need to check if the player is still charging for each action in the charge function and return if they are no longer charging either ability
     */

    String abilityName = "Frozone";

    float passiveRate = 0.02F;
    float passiveIceMulti = 2;

    int spearCostPerBlock = 1;
    float secondaryCost = 0.4F;

    @Override
    default void runPrimaryCharge(Player p, AbilityUtil ability) {
        p.sendMessage(abilityName + " primary charging..");
        p.playSound(p, Sound.BLOCK_NOTE_BLOCK_DIDGERIDOO, 1, 1);
    }

    @Override
    default void runSecondaryCharge(Player p, AbilityUtil ability) {
        p.sendMessage(abilityName + " secondary charging..");
        p.playSound(p, Sound.BLOCK_NOTE_BLOCK_DIDGERIDOO, 1, 1);
    }

    @Override
    default void cancelPrimaryCharge(Player p, AbilityUtil ability) {
        p.sendMessage(abilityName + " primary charged cancelled");
    }

    @Override
    default void cancelSecondaryCharge(Player p, AbilityUtil ability) {
        p.sendMessage(abilityName + " secondary charged cancelled");
        //TilsU.setSecondaryCooldown(p, AbilityUtil.frozone.getSecondaryCooldown());
    }

    @Override
    default void runPrimary(Player p, AbilityUtil ability) {
        p.sendMessage(abilityName + " primary activated!");

        HashMap<Material, Long> useTime = new HashMap<>();
        useTime.put(Material.WOODEN_SPEAR, 15000l);
        useTime.put(Material.GOLDEN_SPEAR, 13750l);
        useTime.put(Material.STONE_SPEAR, 13750l);
        useTime.put(Material.COPPER_SPEAR, 12500l);
        useTime.put(Material.IRON_SPEAR, 11250l);
        useTime.put(Material.DIAMOND_SPEAR, 10000l);
        useTime.put(Material.NETHERITE_SPEAR, 8750l);

        Utils.scheduler.runTaskLater(TilsU.plugin, () -> {
            new BukkitRunnable() {
                ItemStack item = p.getActiveItem();
                long startTime = System.currentTimeMillis();

                public void run() {

                    if (!p.isHandRaised()) {
                        cancel();
                        return;
                    }

                    if (p.getActiveItem().getType() != item.getType()) {
                        cancel();
                        return;
                    }

                    long duration = (long) useTime.get(item.getType()).floatValue();

                    if (System.currentTimeMillis() - startTime > duration) {
                        cancel();
                        return;
                    }

                    if (fuelAmount(p) < 0.05) {
                        p.setCooldown(item, 10);
                        p.playSound(p, Sound.ITEM_SHIELD_BREAK, 0.5F, 1);
                        p.clearActiveItem();
                        return;
                    }

                    Location loc = p.getLocation();

                    if (p.getFallDistance() > 3) {
                        loc.getWorld().spawnParticle(Particle.BLOCK, loc, 30, 1, 0.5, 1, Material.BLUE_ICE.createBlockData());
                        loc.getWorld().playSound(loc, Sound.BLOCK_GLASS_BREAK, 0.5F, 1);
                        loc.getWorld().playSound(loc, Sound.BLOCK_GLASS_BREAK, 0.3F, 1.3F);
                        Vector vec = p.getVelocity().setX(0).setZ(0);
                        vec.multiply(0.7);
                        p.setVelocity(vec);
                        p.setFallDistance((float) (p.getFallDistance() * 0.7));
                        removeFuel(p, spearCostPerBlock * 5);
                        return;
                    }

                    // Snap yaw to the 4 cardinal directions
                    float yaw = (loc.getYaw() % 360 + 360) % 360;
                    int dx = 0, dz = 0;
                    if (yaw >= 315 || yaw < 45) dz = 1;   // south
                    else if (yaw < 135) dx = -1;  // west
                    else if (yaw < 225) dz = -1;  // north
                    else dx = 1;   // east

                    int distance = 1; // blocks in front of the player to the platform's center
                    int cx = loc.getBlockX() + dx * distance;
                    int cz = loc.getBlockZ() + dz * distance;
                    int y = loc.getBlockY() - 1; // block below the player's feet

                    World world = p.getWorld();
                    List<Block> placed = new ArrayList<>();
                    List<BlockDisplay> bD = new ArrayList<>();

                    Block center = world.getBlockAt(cx, y, cz);
                    Location centerLoc = center.getLocation().add(0.5, 0.5, 0.5);

                    for (int x = -1; x <= 1; x++) {
                        for (int z = -1; z <= 1; z++) {

                            Block b = world.getBlockAt(cx + x, y, cz + z);
                            Location blockLoc = b.getLocation().add(0.5, 0.5, 0.5);

                            if (Math.abs(x) == 1 && Math.abs(z) == 1) {
                                if (b.getLocation().getBlock().getType() != Material.ICE && b.getLocation().getBlock().getType() != Material.LIGHT_BLUE_STAINED_GLASS && b.getLocation().getBlock().getType() != Material.GLASS) {
                                    if (blockLoc.getNearbyEntitiesByType(BlockDisplay.class, 0.1).size() == 0) {
                                        Vector vec = blockLoc.toVector().subtract(centerLoc.toVector());
                                        vec.normalize().multiply(-0.5);
                                        blockLoc.setDirection(vec);
                                        //blockLoc.add(vec);
                                        BlockDisplay bl = blockLoc.getWorld().spawn(blockLoc, BlockDisplay.class);
                                        bl.setTransformationMatrix(new Matrix4f().translateLocal(-0.5F, -0.5F, -0.5F).scaleLocal(1.414F, 0.99F, 1).translateLocal(0, 0, 0.5F));
                                        bl.setBlock(Material.PACKED_ICE.createBlockData());
                                        bD.add(bl);
                                    }
                                }
                                continue;
                            }

                            if (b.getType().isAir() || !b.getType().isSolid()) {
                                Collection col = blockLoc.getNearbyEntitiesByType(BlockDisplay.class, 0.1);
                                for (Object bd : col) {
                                    BlockDisplay bd1 = (BlockDisplay) bd;
                                    bd1.remove();
                                }
                                //if (b.getLocation().add(0, -1, 0).getBlock().getType() != Material.ICE && b.getLocation().add(0, -1, 0).getBlock().getType() != Material.LIGHT_BLUE_STAINED_GLASS && b.getLocation().add(0, -1, 0).getBlock().getType() != Material.GLASS)
                                b.setType(Material.PACKED_ICE);
                                placed.add(b);
                                TilsU.drawLine(p.getLocation().add(0, 1, 0), b.getLocation().add(0.5, 0.5, 0.5), 0.1, Particle.DUST, new Particle.DustTransition(Color.fromRGB(94, 156, 255), Color.fromRGB(255, 55, 255), 0.3F));
                                removeFuel(p, spearCostPerBlock);
                            }
                        }
                    }

                    TilsU.scheduler.runTaskLater(TilsU.plugin, () -> {
                        for (BlockDisplay bld : bD) {
                            if (!bld.isDead())
                                bld.remove();
                        }
                        for (Block b : placed) {
                            if (b.getType() == Material.PACKED_ICE)
                                b.setType(Material.AIR);
                        }
                    }, 20L);

                    /**
                     TilsU.scheduler.runTaskLater(TilsU.plugin, () -> {
                     for (Block b : placed) {
                     if (b.getType() == Material.LIGHT_BLUE_STAINED_GLASS)
                     b.setType(Material.GLASS);
                     }
                     for (BlockDisplay bld : bD) {
                     if (!bld.isDead())
                     bld.setBlock(Material.GLASS.createBlockData());
                     }
                     }, 30L);

                     TilsU.scheduler.runTaskLater(TilsU.plugin, () -> {
                     for (Block b : placed) {
                     if (b.getType() == Material.GLASS)
                     b.setType(Material.AIR);
                     }
                     for (BlockDisplay bld : bD) {
                     if (!bld.isDead())
                     bld.remove();
                     }
                     }, 35L);
                     */

                }
            }.runTaskTimer(TilsU.plugin, 0L, 0L);
        }, 1);
    }

    @Override
    default void runSecondary(Player p, AbilityUtil ability) {
        triggerGroundSlam(p, 20, 3, 5, 0.4, 1);
    }

    default void triggerGroundSlam(Player p, int distance, int sideWidth, int scanRange, double launchHeight, long tickDelay) {
        Location loc = p.getLocation();
        World world = loc.getWorld();
        if (world == null) return;

        Vector forward = loc.getDirection().setY(0).normalize();

        Vector left = new Vector(forward.getZ(), 0, -forward.getX()).normalize();
        Vector right = new Vector(-forward.getZ(), 0, forward.getX()).normalize();

        loc.add(forward);

        new BukkitRunnable() {
            int step = 0;

            @Override
            public void run() {
                if (step >= distance) {
                    cancel();
                    return;
                }

                double centerY = scanForBlockY(loc, scanRange);
                if (Double.isNaN(centerY)) {
                    cancel();
                    return;
                }

                loc.setY(centerY);

                popBlock(loc, step, distance, launchHeight);

                Random ran = new Random();

                int big = ran.nextInt(8);
                float spikeHeight = ((float) ran.nextInt(7) + 1) / 10F + (big == 0 ? 1:0);
                float spikeSize = ((float) ran.nextInt(6) / 15F + 0.6F) / 2F + (big == 0 ? 0.1F:0);

                for (int w = 1; w <= sideWidth; w++) {
                    Location leftTarget = loc.clone().add(left.clone().multiply(w));
                    double lY = scanForBlockY(leftTarget, scanRange);
                    if (!Double.isNaN(lY)) {
                        if ((w == sideWidth && ran.nextInt(3) == 1) || w < sideWidth) {
                            leftTarget.setY(lY);
                            popBlock(leftTarget, step, distance, launchHeight - ((w - 1F) / 7F));
                        }
                        if (ran.nextInt(4) == 0) {
                            spawnIceSpike(leftTarget, loc, spikeHeight, spikeSize);
                            if (big == 0)
                                world.playSound(leftTarget, Sound.ENTITY_PLAYER_HURT_FREEZE, 0.3F, 1);
                        }
                    }

                    Location rightTarget = loc.clone().add(right.clone().multiply(w));
                    double rY = scanForBlockY(rightTarget, scanRange);
                    if (!Double.isNaN(rY)) {
                        if ((w == sideWidth && ran.nextInt(3) == 1) || w < sideWidth) {
                            rightTarget.setY(rY);
                            popBlock(rightTarget, step, distance, launchHeight - ((w - 1F) / 7F));
                        }
                        if (ran.nextInt(4) == 0) {
                            spawnIceSpike(rightTarget, loc, spikeHeight, spikeSize);
                            if (big == 0)
                                world.playSound(rightTarget, Sound.ENTITY_PLAYER_HURT_FREEZE, 0.3F, 1);
                        }
                    }
                }

                loc.add(forward);
                step++;
            }
        }.runTaskTimer(TilsU.plugin, 0L, tickDelay);
    }

    private void spawnIceSpike(Location loc, Location pivotLoc, float spikeHeight, float spikeSize) {
        Random ran = new Random();

        World world = loc.getWorld();
        loc = loc.getBlock().getLocation().add(0.5, 0, 0.5);
        Vector vec = pivotLoc.toVector().subtract(loc.toVector()).normalize().multiply(-1).normalize();
        Vector yVec = new Vector(0, 0.6 + ran.nextInt(60)/10F, 0);
        loc.setDirection(vec.add(yVec).normalize());
        List<Material> mats = new ArrayList<>();
        mats.add(Material.BLUE_ICE);
        mats.add(Material.PACKED_ICE);
        mats.add(Material.ICE);

        int ranRotation = ran.nextInt(90);

        float i = 1;
        for (Material material : mats) {
            BlockDisplay b1 = world.spawn(loc.clone().add(0, 1, 0), BlockDisplay.class);
            b1.setBlock(material.createBlockData());
            b1.setTransformationMatrix(new Matrix4f().scaleLocal(spikeSize / 2).translate(-0.5F, -0.5F, -1).rotateLocalZ((float) Math.toRadians(ranRotation)));
            b1.setInterpolationDelay(-1);
            b1.setInterpolationDuration(3);
            float fI = i;
            TilsU.scheduler.runTaskLater(TilsU.plugin, () -> {
                b1.setTransformationMatrix(new Matrix4f().scaleLocal(spikeSize / fI, spikeSize / fI, spikeHeight / 3 + (fI / 4F)).translate(-0.5F, -0.5F, ((fI - 1) * spikeHeight / 3F + fI * (fI - 1) / 8F) / (spikeHeight / 3F + fI / 4F)).rotateLocalZ((float) Math.toRadians(ranRotation)));
                TilsU.scheduler.runTaskLater(TilsU.plugin, () -> {
                    b1.setInterpolationDelay(-1);
                    b1.setInterpolationDuration(4);
                    b1.setTransformationMatrix(new Matrix4f().scaleLocal(spikeSize / fI, spikeSize / fI, spikeHeight / 3 + (fI / 4F)).translate(-0.5F, -0.5F, -1 - ((mats.size() - fI)) / 2F).rotateLocalZ((float) Math.toRadians(ranRotation)));
                    TilsU.scheduler.runTaskLater(TilsU.plugin, () -> {
                        b1.remove();
                    }, 4);
                }, 6);
            }, 1);
            i++;
        }
    }

    private void popBlock(Location targetLoc, int step, int maxDistance, double baseHeight) {
        Random ran = new Random();
        Block block = targetLoc.getBlock();
        if (block.getType().isAir() || !block.getType().isSolid()) return;

        BlockData data = block.getBlockData();
        World world = targetLoc.getWorld();

        Location spawnLoc = new Location(world, block.getX() + 0.5, block.getY() + 1, block.getZ() + 0.5);

        if (ran.nextInt(5) == 0) {
            world.spawnParticle(Particle.DUST_PILLAR, spawnLoc.clone(), 3, 0.2, 0, 0.2, Material.BLUE_ICE.createBlockData());
        }

        //block.setType(Material.AIR);

        //FallingBlock fb = world.spawn(spawnLoc, FallingBlock.class);
        //fb.setDropItem(false);
        //fb.setHurtEntities(false);

        double randomBoost = ThreadLocalRandom.current().nextDouble(0.0, 0.1);
        double taper = (double) step / maxDistance * (baseHeight * 0.5);
        double yVel = Math.max(0.1, baseHeight + randomBoost - taper);

        BlockDisplay bl = world.spawn(spawnLoc, BlockDisplay.class);
        bl.setTransformationMatrix(new Matrix4f().translate(-0.5F, -1, -0.5F).scaleLocal(1.01F, 0.99F, 1.01F));
        bl.setInterpolationDuration(3);
        bl.setInterpolationDelay(-1);
        bl.setBlock(Material.ICE.createBlockData());

        TilsU.scheduler.runTaskLater(TilsU.plugin, () -> {
            bl.setTransformationMatrix(new Matrix4f().translate(-0.5F, (float) (-1 + yVel), -0.5F).scaleLocal(1.01F, (float) (1.01F + yVel), 1.01F));
            TilsU.scheduler.runTaskLater(TilsU.plugin, () -> {
                bl.setInterpolationDuration(5);
                bl.setInterpolationDelay(-1);
                bl.setTransformationMatrix(new Matrix4f().translate(-0.5F, -1, -0.5F).scaleLocal(1.01F, 0.99F, 1.01F));
                TilsU.scheduler.runTaskLater(TilsU.plugin, () -> {
                    bl.remove();
                }, 5);
            }, 3);
        }, 1);

        //fb.setVelocity(new Vector(0, yVel, 0));
    }


    static double scanForBlockY(Location loc, int scanSize) {
        double y = loc.getY();
        for (int i = scanSize; i > -scanSize; i--) {
            loc.setY(y + i);
            if (loc.getBlock().isSolid() && loc.getBlock().isCollidable()) {
                return loc.getY();
            }
        }
        return Double.NaN;
    }

    @Override
    default boolean tickShiftPassive(Player p, AbilityUtil ability) {

        return true;
    }

    @Override
    default boolean tickPassive(Player p, AbilityUtil ability) {

        float amount = p.getExp();
        float added = passiveRate / 20;

        if (Tag.ICE.isTagged(p.getLocation().add(0, -1, 0).getBlock().getType()))
            added = added * passiveIceMulti;

        amount = amount + added;

        if (amount > 1)
            amount = 1;

        p.setExp(amount);

        return true;
    }

    @Override
    default void selectAbility(Player p, AbilityUtil ability) {
        p.sendMessage("selected ability " + abilityName + "!");
    }

    @Override
    default void unselectAbility(Player p, AbilityUtil ability) {
        p.sendMessage("unselected ability " + abilityName + "!");
    }

    static void removeFuel(Player p, float amount) {
        float xp = p.getExp() - (amount / 100);
        if (xp < 0)
            xp = 0;
        p.setExp(xp);
    }

    static void addFuel(Player p, float amount) {
        float xp = p.getExp() + (amount / 100);
        if (xp > 1)
            xp = 1;
        p.setExp(xp);
    }

    static float fuelAmount(Player p) {
        return p.getExp();
    }
}
