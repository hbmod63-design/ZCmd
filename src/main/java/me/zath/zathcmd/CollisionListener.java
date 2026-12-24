package me.zath.zathcmd;

import org.bukkit.Bukkit;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.scoreboard.*;

public class CollisionListener implements Listener {
    CollisionListener(ZathCmd main) {
        Bukkit.getScheduler().runTaskTimer(main, this::update, 1L, 40L);
    }

    private void update() {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            viewer.setCollidable(false);
            Scoreboard sb = viewer.getScoreboard();
            for (Player target : Bukkit.getOnlinePlayers()) {
                Team team = sb.getEntryTeam(target.getName());
                if (team == null) {
                    team = sb.getTeam("zc_nocol");
                    if (team == null) team = sb.registerNewTeam("zc_nocol");
                    team.addEntry(target.getName());
                }
                team.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
            }
        }
    }

    @EventHandler
    public void onSpawn(CreatureSpawnEvent e) {
        e.getEntity().setCollidable(false);
    }

    @EventHandler
    public void onLoad(EntitiesLoadEvent e) {
        for (Entity en : e.getEntities())
            if (en instanceof LivingEntity l) l.setCollidable(false);
    }
}
