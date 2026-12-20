package com.rainbowsmp.hidearmor.user.visibility;

import com.rainbowsmp.hidearmor.user.ArmorUser;
import com.rainbowsmp.hidearmor.user.manager.ArmorUserManager;
import com.rainbowsmp.hidearmor.util.packet.ArmorPackets;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public record ArmorRefresher(@NotNull Plugin plugin, @NotNull ArmorUserManager users) {

	public void refresh(@NotNull Player player) {
		final ArmorUser user = this.users.get(player);

		if (user == null || !player.isOnline()) {
			return;
		}

		ArmorVisibility.update(user);
		ArmorPackets.own(player);
		ArmorPackets.viewers(player);
	}

	public void refreshLater(@NotNull Player player, int delay) {
		final ArmorUser user = this.users.get(player);

		if (user == null || !user.hidden()) {
			return;
		}

		final int due = this.plugin.getServer().getCurrentTick() + delay;

		if (due <= user.refreshTick()) {
			return;
		}

		user.refreshTick(due);
		player.getScheduler().runDelayed(this.plugin, task -> refresh(player), null, delay);
	}

	public void refreshOwnLater(@NotNull Player player) {
		final ArmorUser user = this.users.get(player);

		if (user == null || !user.hidden()) {
			return;
		}

		final int due = this.plugin.getServer().getCurrentTick() + 1;

		if (due <= user.ownRefreshTick()) {
			return;
		}

		user.ownRefreshTick(due);

		player.getScheduler()
				.runDelayed(this.plugin, task -> {
					ArmorVisibility.update(user);
					ArmorPackets.own(player);
				}, null, 1);
	}

	public void reveal(@NotNull Player player) {
		final ArmorUser user = this.users.get(player);

		if (user == null || !user.hidden()) {
			return;
		}

		ArmorVisibility.reveal(user);
		ArmorPackets.ownUnmodified(player);
	}
}