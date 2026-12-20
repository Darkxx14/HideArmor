package com.rainbowsmp.hidearmor.loader;

import com.google.gson.Gson;
import io.papermc.paper.plugin.loader.PluginClasspathBuilder;
import io.papermc.paper.plugin.loader.PluginLoader;
import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import com.rainbowsmp.hidearmor.loader.internal.PluginLibraries;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@SuppressWarnings({"UnstableApiUsage", "unused"})
public final class HideArmorLibraryLoader implements PluginLoader {

	private static final String LIBRARIES_RESOURCE = "/paper-libraries.json";
	private static final Gson GSON = new Gson();

	@Override
	public void classloader(@NotNull PluginClasspathBuilder classpathBuilder) {
		final MavenLibraryResolver resolver = new MavenLibraryResolver();
		final PluginLibraries libraries = load();

		libraries.asDependencies().forEach(resolver::addDependency);
		libraries.asRepositories().forEach(resolver::addRepository);

		classpathBuilder.addLibrary(resolver);
	}

	private @NotNull PluginLibraries load() {
		final InputStream stream = Objects.requireNonNull(
				getClass().getResourceAsStream(LIBRARIES_RESOURCE),
				LIBRARIES_RESOURCE + " not found on classpath"
		);

		try (stream) {
			return GSON.fromJson(
					new InputStreamReader(stream, StandardCharsets.UTF_8),
					PluginLibraries.class
			);
		} catch (final IOException exception) {
			throw new IllegalStateException("Failed to load Paper libraries", exception);
		}
	}
}