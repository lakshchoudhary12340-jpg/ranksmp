package com.rankplugins.rankweapons;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class RankWeapons extends JavaPlugin implements CommandExecutor {
    private WeaponManager manager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        manager = new WeaponManager(this);
        getServer().getPluginManager().registerEvents(new WeaponListener(this, manager), this);
        getCommand("rankweapons").setExecutor(this);
        // safety net: keeps everyone's inventory correct even if something odd happens
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) manager.sync(p, false);
        }, 100L, 100L);
        getLogger().info("RankWeapons enabled.");
    }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] a) {
        if (a.length >= 1 && a[0].equalsIgnoreCase("sync") && s.hasPermission("rankweapons.admin")) {
            for (Player p : Bukkit.getOnlinePlayers()) manager.sync(p, true);
            s.sendMessage(WeaponManager.color("&aSynced weapons for all online players."));
            return true;
        }
        s.sendMessage(WeaponManager.color("&6&l━━ Rank weapons ━━"));
        for (Weapon w : Weapon.values()) {
            s.sendMessage(WeaponManager.color("&e#" + w.rank + " &7- " + w.display));
        }
        return true;
    }
}
