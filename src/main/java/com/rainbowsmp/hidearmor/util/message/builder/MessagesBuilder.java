package com.rainbowsmp.hidearmor.util.message.builder;

import com.rainbowsmp.hidearmor.config.ConfigType;
import com.rainbowsmp.hidearmor.config.registry.ConfigRegistry;
import com.rainbowsmp.hidearmor.util.message.builder.object.MessageContext;
import com.rainbowsmp.hidearmor.util.message.builder.object.MessageType;
import com.rainbowsmp.hidearmor.util.message.effect.SoundEffect;
import com.rainbowsmp.hidearmor.util.message.render.ActionBarRenderer;
import com.rainbowsmp.hidearmor.util.message.render.ChatRenderer;
import com.rainbowsmp.hidearmor.util.message.render.TitleRenderer;
import com.rainbowsmp.hidearmor.util.text.TextParser;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.UnaryOperator;

public final class MessagesBuilder {

	private final ConfigRegistry configs;
	private final Audience audience;
	private final Player player;

	private final Map<String, String> placeholders = new HashMap<>();
	private String id;

	private UnaryOperator<Component> interceptor;

	private ConfigType configType = ConfigType.LANGUAGE;
	private String basePath = "messages";

	public MessagesBuilder(@NotNull ConfigRegistry configs, @NotNull CommandSender sender) {
		this.configs = configs;
		this.audience = sender;
		this.player = sender instanceof Player p ? p : null;
	}

	public MessagesBuilder(@NotNull ConfigRegistry configs, @NotNull Audience audience) {
		this.configs = configs;
		this.audience = audience;
		this.player = audience instanceof Player p ? p : null;
	}

	public @NotNull MessagesBuilder id(@NotNull String id) {
		this.id = id;
		return this;
	}

	public @NotNull MessagesBuilder placeholder(@NotNull String key, @NotNull String value) {
		this.placeholders.put(key, value);
		return this;
	}

	public @NotNull MessagesBuilder config(@NotNull ConfigType type) {
		this.configType = type;
		return this;
	}

	public @NotNull MessagesBuilder base(@NotNull String basePath) {
		this.basePath = basePath;
		return this;
	}

	public @NotNull MessagesBuilder interceptor(@NotNull UnaryOperator<Component> interceptor) {
		this.interceptor = interceptor;
		return this;
	}

	public void send() {
		Objects.requireNonNull(this.id, "Message id must be set");

		final ConfigurationSection section = this.configs
				.get(this.configType)
				.getConfigurationSection(this.basePath + "." + this.id);

		if (section == null || !section.getBoolean("enabled", true)) {
			return;
		}

		final Set<MessageType> types = MessageType.parse(section.getString("type"));

		if (types.isEmpty()) {
			return;
		}

		final MessageContext context = context();

		chat(section, types, context);
		actionBar(section, types, context);
		title(section, types, context);
		sound(section);
	}

	private @NotNull MessageContext context() {
		final String prefix = this.configs
				.get(ConfigType.LANGUAGE)
				.getString("prefix", "");

		final MessageContext context = new MessageContext(this.placeholders);
		context.component("prefix", TextParser.parse(this.audience, prefix));

		if (this.interceptor != null) {
			context.interceptor(this.interceptor);
		}

		return context;
	}

	private void chat(
			@NotNull ConfigurationSection section,
			@NotNull Set<MessageType> types,
			@NotNull MessageContext context
	) {
		if (!types.contains(MessageType.CHAT)) {
			return;
		}

		ChatRenderer.render(this.audience, this.player, section.getConfigurationSection("chat"), context);
	}

	private void actionBar(
			@NotNull ConfigurationSection section,
			@NotNull Set<MessageType> types,
			@NotNull MessageContext context
	) {
		if (this.player == null || !types.contains(MessageType.ACTION_BAR)) {
			return;
		}

		ActionBarRenderer.render(this.player, section.getConfigurationSection("action_bar"), context);
	}

	private void title(
			@NotNull ConfigurationSection section,
			@NotNull Set<MessageType> types,
			@NotNull MessageContext context
	) {
		if (this.player == null || !types.contains(MessageType.TITLE)) {
			return;
		}

		TitleRenderer.render(this.player, section.getConfigurationSection("title"), context);
	}

	private void sound(@NotNull ConfigurationSection section) {
		final ConfigurationSection sound = section.getConfigurationSection("sound");

		if (this.player == null || sound == null) {
			return;
		}

		SoundEffect.play(this.player, sound);
	}
}