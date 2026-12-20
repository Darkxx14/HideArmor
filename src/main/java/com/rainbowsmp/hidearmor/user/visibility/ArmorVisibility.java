package com.rainbowsmp.hidearmor.user.visibility;

import com.rainbowsmp.hidearmor.HideArmor;
import com.rainbowsmp.hidearmor.config.Settings;
import com.rainbowsmp.hidearmor.user.ArmorUser;
import lombok.experimental.UtilityClass;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class ArmorVisibility {

	public void update(@NotNull ArmorUser user) {
		final Settings settings = HideArmor.INSTANCE.settings();
		final Player player = user.player();
		final boolean conceal = user.hidden() && allowed(player, settings);
		final boolean flying = player.isGliding() && !player.isInvisible();

		user.concealArmor(conceal);
		user.concealElytra(conceal && settings.hideElytra() && !(flying && settings.showElytraWhileGliding()));
	}

	public void reveal(@NotNull ArmorUser user) {
		user.concealArmor(false);
		user.concealElytra(false);
	}

	private boolean allowed(@NotNull Player player, @NotNull Settings settings) {
		if (player.getGameMode() == GameMode.CREATIVE) {
			return false;
		}

		if (player.isInvisible() && !settings.hideWhenInvisible()) {
			return false;
		}

		return !settings.disabledWorlds().contains(player.getWorld().getName());
	}
}