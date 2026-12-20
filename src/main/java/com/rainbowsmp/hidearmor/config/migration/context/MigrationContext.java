package com.rainbowsmp.hidearmor.config.migration.context;

import org.jetbrains.annotations.NotNull;

public record MigrationContext(
		@NotNull String file,
		@NotNull String version,
		@NotNull String backupFolder,
		boolean backupEnabled
) {}