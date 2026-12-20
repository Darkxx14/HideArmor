package com.rainbowsmp.hidearmor.util.message;

import com.rainbowsmp.hidearmor.config.registry.ConfigRegistry;
import com.rainbowsmp.hidearmor.util.message.builder.MessagesBuilder;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.audience.Audience;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public final class Messages {

	private static ConfigRegistry configs;

	public static void load(@NotNull ConfigRegistry registry) {
		configs = registry;
	}

	@Contract("_ -> new")
	public static @NotNull MessagesBuilder create(@NotNull CommandSender sender) {
		return new MessagesBuilder(configs, sender);
	}

	@Contract("_ -> new")
	public static @NotNull MessagesBuilder create(@NotNull Audience audience) {
		return new MessagesBuilder(configs, audience);
	}
}