package com.rainbowsmp.hidearmor.config.registry;

import com.rainbowsmp.hidearmor.config.ConfigType;
import com.rainbowsmp.hidearmor.config.migration.ConfigMigrator;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.EnumMap;
import java.util.Map;

public record ConfigRegistry(@NotNull Plugin plugin, @NotNull Map<ConfigType, YamlConfiguration> configs) {

	public static @NotNull ConfigRegistry load(@NotNull Plugin plugin) {
		final ConfigRegistry registry = new ConfigRegistry(plugin, new EnumMap<>(ConfigType.class));
		registry.reloadAll();

		return registry;
	}

	public @NotNull YamlConfiguration get(@NotNull ConfigType type) {
		return this.configs.get(type);
	}

	public void reloadAll() {
		for (final ConfigType type : ConfigType.values()) {
			final File file = new File(this.plugin.getDataFolder(), type.path());

			saveDefault(file, type);
			new ConfigMigrator(this.plugin, type.migration()).migrate();

			this.configs.put(type, YamlConfiguration.loadConfiguration(file));
		}
	}

	private void saveDefault(@NotNull File file, @NotNull ConfigType type) {
		if (file.exists()) {
			return;
		}

		this.plugin.saveResource(type.path(), false);
	}
}