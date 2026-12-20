package com.rainbowsmp.hidearmor.hook.impl;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import com.rainbowsmp.hidearmor.HideArmor;
import com.rainbowsmp.hidearmor.user.ArmorUser;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PlaceholderAPIHook extends PlaceholderExpansion {

	@Override
	public @NotNull String getIdentifier() {
		return "hidearmor";
	}

	@Override
	public @NotNull String getAuthor() {
		return "darkxx";
	}

	@Override
	public @NotNull String getVersion() {
		return HideArmor.INSTANCE.plugin()
				.getPluginMeta()
				.getVersion();
	}

	@Override
	public boolean persist() {
		return true;
	}

	@Override
	public @Nullable String onPlaceholderRequest(Player player, @NotNull String params) {
		if (player == null || !params.equals("status")) {
			return null;
		}

		final ArmorUser user = HideArmor.INSTANCE.users().get(player);

		if (user == null) {
			return null;
		}

		return String.valueOf(user.hidden());
	}
}