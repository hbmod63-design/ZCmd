package me.zath.zathcmd;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.*;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ZathCmd extends JavaPlugin implements Listener {
    final Set<String> allowed = ConcurrentHashMap.newKeySet();
    private final Map<UUID, PermissionAttachment> kits = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        allowed.addAll(getConfig().getStringList("allowed"));
        var pm = Bukkit.getPluginManager();
        pm.registerEvents(this, this);
        pm.registerEvents(new HideListener(this), this);
        pm.registerEvents(new DupeListener(this), this);
        pm.registerEvents(new CollisionListener(this), this);
        Bukkit.getOnlinePlayers().forEach(this::applyKits);
    }

    @Override
    public void onDisable() {
        Bukkit.getOnlinePlayers().forEach(this::removeKits);
    }

    boolean isOwner(CommandSender s) {
        if (s instanceof ConsoleCommandSender) return true;
        return s instanceof Player && getConfig().getStringList("owners")
                .stream().anyMatch(n -> n.equalsIgnoreCase(s.getName()));
    }

    boolean canSee(CommandSender s) {
        return isOwner(s) || (s instanceof Player p
                && allowed.contains(p.getUniqueId().toString()));
    }

    private void applyKits(Player p) {
        removeKits(p);
        if (!getConfig().getBoolean("ntfp")) return;
        PermissionAttachment a = p.addAttachment(this);
        a.setPermission("playerkits.bypass.cooldown", false);
        a.setPermission("playerkits.bypass.onetime", false);
        kits.put(p.getUniqueId(), a);
    }

    private void removeKits(Player p) {
        PermissionAttachment a = kits.remove(p.getUniqueId());
        if (a != null) p.removeAttachment(a);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        applyKits(p);
        if (!getConfig().getBoolean("fast-join")) return;
        p.setSendViewDistance(4);
        Bukkit.getScheduler().runTaskLater(this, () -> {
            if (p.isOnline())
                p.setSendViewDistance(p.getWorld().getSendViewDistance());
        }, 100L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        removeKits(e.getPlayer());
    }

    @Override
    public boolean onCommand(CommandSender s, Command c, String label, String[] args) {
        if (!isOwner(s)) {
            s.sendMessage("§cUnknown or incomplete command.");
            return true;
        }
        if (c.getName().equals("ntfp")) {
            boolean on = !getConfig().getBoolean("ntfp");
            getConfig().set("ntfp", on);
            saveConfig();
            Bukkit.getOnlinePlayers().forEach(this::applyKits);
            s.sendMessage(on ? "§aتم تشغيل كولداون الكيتات" : "§cتم إطفاؤه");
            return true;
        }
        if (args.length != 1) {
            s.sendMessage("§eاستخدم: /" + label + " <اسم اللاعب>");
            return true;
        }
        var target = Bukkit.getOfflinePlayer(args[0]);
        String id = target.getUniqueId().toString();
        if (c.getName().equals("showpl")) allowed.add(id);
        else allowed.remove(id);
        getConfig().set("allowed", new ArrayList<>(allowed));
        saveConfig();
        if (target.getPlayer() != null) target.getPlayer().updateCommands();
        s.sendMessage("§aتم.");
        return true;
    }
}
