package me.zath.zathcmd;

import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import java.util.*;

public class DupeListener implements Listener {
    private final ZathCmd main;
    // الأغراض التي رفعها اللاعب من خانتها ولم يضعها بعد
    private final Map<UUID, Map<ItemStack, Integer>> held = new HashMap<>();

    DupeListener(ZathCmd main) { this.main = main; }

    private boolean special(ItemStack i) {
        return i != null && !i.getType().isAir() && i.hasItemMeta();
    }

    @EventHandler(ignoreCancelled = true)
    public void onCreative(InventoryCreativeEvent e) {
        Player p = (Player) e.getWhoClicked();
        if (main.isOwner(p)) return;
        ItemStack old = e.getCurrentItem(), neu = e.getCursor();
        var bag = held.computeIfAbsent(p.getUniqueId(), k -> new HashMap<>());
        boolean same = special(old) && special(neu) && old.isSimilar(neu);

        if (special(neu)) {
            int need = neu.getAmount() - (same ? old.getAmount() : 0);
            int have = bag.getOrDefault(neu.asOne(), 0);
            if (need > 0) {
                if (have >= need) bag.put(neu.asOne(), have - need);
                else if (have > 0 || p.getInventory().containsAtLeast(neu, 1)) {
                    e.setCancelled(true);
                    p.updateInventory();
                    p.sendMessage("§cممنوع نسخ الأغراض!");
                    return;
                }
            } else if (need < 0) bag.merge(neu.asOne(), -need, Integer::sum);
        }
        if (special(old) && !same)
            bag.merge(old.asOne(), old.getAmount(), Integer::sum);
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(InventoryClickEvent e) {
        Player p = (Player) e.getWhoClicked();
        if (main.isOwner(p)) return;
        if (e.getClick() == ClickType.MIDDLE
                || e.getAction() == InventoryAction.CLONE_STACK)
            e.setCancelled(true);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        held.remove(e.getPlayer().getUniqueId());
    }
}
