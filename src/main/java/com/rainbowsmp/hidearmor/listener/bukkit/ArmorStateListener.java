package com.rainbowsmp.hidearmor.listener.bukkit;

import io.papermc.paper.event.entity.EntityEquipmentChangedEvent;
import com.rainbowsmp.hidearmor.HideArmor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

public final class ArmorStateListener implements Listener {

	public static void register(@NotNull Plugin plugin) {
		plugin.getServer().getPluginManager().registerEvents(new ArmorStateListener(), plugin);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void equipment(@NotNull EntityEquipmentChangedEvent event) {
		if (!(event.getEntity() instanceof Player player)) {
			return;
		}

		for (final EquipmentSlot slot : event.getEquipmentChanges().keySet()) {
			if (!slot.isArmor()) {
				continue;
			}

			HideArmor.INSTANCE.refresher().refreshOwnLater(player);
			return;
		}
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void respawn(@NotNull PlayerRespawnEvent event) {
		HideArmor.INSTANCE.refresher().refreshLater(event.getPlayer(), 2);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void world(@NotNull PlayerChangedWorldEvent event) {
		HideArmor.INSTANCE.refresher().refreshLater(event.getPlayer(), 2);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void gameMode(@NotNull PlayerGameModeChangeEvent event) {
		revealForCreative(event);
		HideArmor.INSTANCE.refresher().refreshLater(event.getPlayer(), 2);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void glide(@NotNull EntityToggleGlideEvent event) {
		if (!(event.getEntity() instanceof Player player)) {
			return;
		}

		HideArmor.INSTANCE.refresher().refreshLater(player, 1);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void potion(@NotNull EntityPotionEffectEvent event) {
		if (!(event.getEntity() instanceof Player player)) {
			return;
		}

		if (!PotionEffectType.INVISIBILITY.equals(event.getModifiedType())) {
			return;
		}

		HideArmor.INSTANCE.refresher().refreshLater(player, 2);
	}

	private void revealForCreative(@NotNull PlayerGameModeChangeEvent event) {
		if (event.getNewGameMode() != GameMode.CREATIVE) {
			return;
		}

		HideArmor.INSTANCE.refresher().reveal(event.getPlayer());
	}
}