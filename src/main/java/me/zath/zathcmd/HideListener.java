package me.zath.zathcmd;

import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.*;
import org.bukkit.event.server.ServerCommandEvent;
import java.util.Set;

public class HideListener implements Listener {
    private static final Set<String> HIDDEN = Set.of("pl", "plugins", "ver",
            "version", "about", "icanhasbukkit", "help", "?", "paper", "spigot");
    private final ZathCmd main;

    HideListener(ZathCmd main) { this.main = main; }

    private String base(String word) {
        word = word.toLowerCase().replace("/", "");
        return word.substring(word.lastIndexOf(':') + 1);
    }

    private boolean reveals(String line) {
        String[] w = line.trim().split("\\s+");
        if (w[0].contains(":") || HIDDEN.contains(base(w[0]))) return true;
        if (!base(w[0]).equals("execute")) return false;
        for (int i = 1; i < w.length - 1; i++)
            if (w[i].equals("run") && HIDDEN.contains(base(w[i + 1]))) return true;
        return false;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onCommand(PlayerCommandPreprocessEvent e) {
        Player p = e.getPlayer();
        String cmd = base(e.getMessage().split(" ")[0]);
        boolean opBlocked = p.isOp() && !main.isOwner(p)
                && main.getConfig().getStringList("op-blocked-commands").contains(cmd);
        boolean kitCheat = main.getConfig().getBoolean("ntfp") && !main.isOwner(p)
                && e.getMessage().toLowerCase()
                .matches("/(\\S+:)?(kit|kits|playerkits)\\s+(give|reset)\\b.*");
        if (opBlocked || kitCheat || (!main.canSee(p) && reveals(e.getMessage()))) {
            e.setCancelled(true);
            p.sendMessage("§cUnknown or incomplete command.");
        }
    }

    @EventHandler
    public void onSend(PlayerCommandSendEvent e) {
        if (main.canSee(e.getPlayer())) return;
        e.getCommands().removeIf(c -> c.contains(":") || HIDDEN.contains(c)
                || c.equals("showpl") || c.equals("noshowpl") || c.equals("ntfp"));
    }

    @EventHandler
    public void onTab(AsyncTabCompleteEvent e) {
        if (e.getSender() instanceof Player p && e.getBuffer().startsWith("/")
                && !main.canSee(p) && reveals(e.getBuffer()))
            e.setCancelled(true);
    }

    @EventHandler
    public void onBlock(ServerCommandEvent e) {
        if (e.getSender() instanceof BlockCommandSender && reveals(e.getCommand()))
            e.setCancelled(true);
    }
}
