package com.rainbowsmp.hidearmor.command.internal;

import lombok.experimental.UtilityClass;
import com.rainbowsmp.hidearmor.command.ReloadCommand;
import com.rainbowsmp.hidearmor.command.ToggleArmorCommand;
import org.bukkit.plugin.Plugin;
import org.incendo.cloud.annotations.AnnotationParser;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.paper.PaperCommandManager;
import org.incendo.cloud.paper.util.sender.PaperSimpleSenderMapper;
import org.incendo.cloud.paper.util.sender.Source;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class HideArmorCommandManager {

	public void of(@NotNull Plugin plugin) {
		final PaperCommandManager<Source> manager = PaperCommandManager
				.builder(PaperSimpleSenderMapper.simpleSenderMapper())
				.executionCoordinator(ExecutionCoordinator.simpleCoordinator())
				.buildOnEnable(plugin);

		final AnnotationParser<Source> parser = new AnnotationParser<>(manager, Source.class);

		parser.parse(new ToggleArmorCommand());
		parser.parse(new ReloadCommand());
	}
}