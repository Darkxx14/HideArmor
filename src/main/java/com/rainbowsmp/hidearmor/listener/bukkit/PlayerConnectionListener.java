package com.rainbowsmp.hidearmor.listener.bukkit;

import com.rainbowsmp.hidearmor.HideArmor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public final class PlayerConnectionListener implements Listener {

	public static void register(@NotNull Plugin plugin) {
		plugin.getServer().getPluginManager().registerEvents(new PlayerConnectionListener(), plugin);
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void join(@NotNull PlayerJoinEvent event) {
		HideArmor.INSTANCE.users().load(event.getPlayer());
		HideArmor.INSTANCE.refresher().refreshLater(event.getPlayer(), 2);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void quit(@NotNull PlayerQuitEvent event) {
		HideArmor.INSTANCE.users().invalidate(event.getPlayer());
	}
}