package org.pat.abilities.Listeners.AbilityListeners;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.pat.abilities.Abilities;
import org.pat.abilities.Objects.AbilityUtil;
import org.pat.pattyEssentialsV3.Utils;

import java.util.UUID;

public class FrozoneEvents implements Listener {

    @EventHandler
    public void fallingBlockCheck(EntityChangeBlockEvent e) {

//        if (e.getEntity() instanceof FallingBlock fb) {
//            if (fb.getPassengers().size() > 0 && fb.getPassengers().get(0) instanceof BlockDisplay bd) {
//                bd.remove();
//                e.setCancelled(true);
//            }
//        }

    }

}
