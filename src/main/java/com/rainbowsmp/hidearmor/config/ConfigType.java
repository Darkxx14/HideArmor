package com.rainbowsmp.hidearmor.config;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import com.rainbowsmp.hidearmor.config.migration.context.MigrationContext;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum ConfigType {

	CONFIGURATION(
			"configuration.yml",
			new MigrationContext("configuration.yml", "config_version", "backup", true)
	),

	LANGUAGE(
			"language.yml",
			new MigrationContext("language.yml", "config_version", "backup", true)
	);

	private final String path;
	private final MigrationContext migration;
}