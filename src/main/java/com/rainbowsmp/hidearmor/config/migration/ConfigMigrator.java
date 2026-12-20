package com.rainbowsmp.hidearmor.config.migration;

import com.rainbowsmp.hidearmor.config.migration.context.MigrationContext;
import com.rainbowsmp.hidearmor.util.logger.HideArmorLogger;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public record ConfigMigrator(@NotNull Plugin plugin, @NotNull MigrationContext context) {

	public void migrate() {
		final File file = new File(this.plugin.getDataFolder(), this.context.file());
		final YamlConfiguration current = YamlConfiguration.loadConfiguration(file);

		try (final InputStream stream = this.plugin.getResource(this.context.file())) {
			if (stream == null) {
				return;
			}

			final YamlConfiguration latest = YamlConfiguration.loadConfiguration(
					new InputStreamReader(stream, StandardCharsets.UTF_8)
			);
			final int version = current.getInt(this.context.version());

			if (version >= latest.getInt(this.context.version())) {
				return;
			}

			backup(file, version);

			for (final String key : current.getKeys(true)) {
				if (key.equals(this.context.version())
						|| current.isConfigurationSection(key)
						|| !latest.contains(key)
						|| latest.isConfigurationSection(key)) {
					continue;
				}

				latest.set(key, current.get(key));
			}

			latest.save(file);
			HideArmorLogger.info("Migrated " + this.context.file());
		} catch (final IOException exception) {
			HideArmorLogger.warn("Failed to migrate " + this.context.file() + ": " + exception.getMessage());
		}
	}

	private void backup(@NotNull File file, int version) throws IOException {
		if (!this.context.backupEnabled()) {
			return;
		}

		final File folder = new File(this.plugin.getDataFolder(), this.context.backupFolder());
		Files.createDirectories(folder.toPath());

		Files.copy(
				file.toPath(),
				new File(folder, this.context.file() + "_" + version + ".yml").toPath(),
				StandardCopyOption.REPLACE_EXISTING
		);
	}
}