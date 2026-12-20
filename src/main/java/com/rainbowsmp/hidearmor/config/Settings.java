package com.rainbowsmp.hidearmor.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public record Settings(
		boolean defaultHidden,
		boolean hideFromSelf,
		boolean hideFromOthers,
		boolean hideElytra,
		boolean showElytraWhileGliding,
		boolean hideWhenInvisible,
		int cooldownSeconds,
		@NotNull Set<String> disabledWorlds
) {

	public static @NotNull Settings load(@NotNull FileConfiguration config) {
		return new Settings(
				config.getBoolean("armor.default_hidden", false),
				config.getBoolean("armor.hide_from.self", true),
				config.getBoolean("armor.hide_from.others", true),
				config.getBoolean("elytra.hide", true),
				config.getBoolean("elytra.show_while_gliding", true),
				config.getBoolean("armor.hide_when_invisible", false),
				Math.max(0, config.getInt("command.cooldown_seconds", 0)),
				Set.copyOf(config.getStringList("armor.disabled_worlds"))
		);
	}
}