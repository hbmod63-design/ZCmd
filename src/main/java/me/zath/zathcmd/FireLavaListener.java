package me.zath.zathcmd;

import org.bukkit.Material;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public class FireLavaListener implements Listener {

    private boolean isFire(Material m) {
        return m == Material.FIRE || m == Material.SOUL_FIRE;
    }

    // اللافا لا تتحرك
    @EventHandler
    public void onFlow(BlockFromToEvent e) {
        if (e.getBlock().getType() == Material.LAVA) e.setCancelled(true);
    }

    // اللافا لا تتحول إلى حجر أو أوبسيديان
    @EventHandler
    public void onForm(BlockFormEvent e) {
        if (e.getBlock().getType() == Material.LAVA) e.setCancelled(true);
    }

    // النار لا تنتشر
    @EventHandler
    public void onSpread(BlockSpreadEvent e) {
        if (isFire(e.getSource().getType())) e.setCancelled(true);
    }

    // النار لا تنطفئ من نفسها
    @EventHandler
    public void onFade(BlockFadeEvent e) {
        if (isFire(e.getBlock().getType())) e.setCancelled(true);
    }

    @EventHandler
    public void onBurn(BlockBurnEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onIgnite(BlockIgniteEvent e) {
        var c = e.getCause();
        if (c == BlockIgniteEvent.IgniteCause.LAVA
                || c == BlockIgniteEvent.IgniteCause.SPREAD)
            e.setCancelled(true);
    }

    @EventHandler
    public void onTnt(TNTPrimeEvent e) {
        var c = e.getCause();
        if (c == TNTPrimeEvent.PrimeCause.FIRE) e.setCancelled(true);
    }

    @EventHandler
    public void onCombust(EntityCombustEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        switch (e.getCause()) {
            case FIRE, FIRE_TICK, LAVA -> {
                e.setCancelled(true);
                e.getEntity().setFireTicks(0);
            }
            default -> { }
        }
    }
}
