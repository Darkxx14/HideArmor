package com.rainbowsmp.hidearmor.util.text.tags;

import com.rainbowsmp.hidearmor.util.text.TextParser;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Modifying;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public final class PlaceholderAPITag implements Modifying {

	@Override
	public @NotNull Component apply(@NotNull Component current, int depth) {
		if (depth != 0) {
			return Component.empty();
		}

		return current;
	}

	public static @NotNull TagResolver create(@NotNull Audience audience) {
		return TagResolver.resolver(Set.of("papi", "placeholderapi"), (args, ctx) -> {
			final String placeholder = args.popOr("The papi tag must be a placeholder.").value();

			if (!(audience instanceof Player player) || !Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
				return Tag.preProcessParsed("");
			}

			String parsed = PlaceholderAPI.setPlaceholders(player, '%' + placeholder + '%');
			parsed = TextParser.legacy(parsed);

			return Tag.preProcessParsed(parsed);
		});
	}
}