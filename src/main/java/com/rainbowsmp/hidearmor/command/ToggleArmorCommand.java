package com.rainbowsmp.hidearmor.command;

import com.rainbowsmp.hidearmor.HideArmor;
import com.rainbowsmp.hidearmor.user.ArmorUser;
import com.rainbowsmp.hidearmor.util.message.Messages;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;
import org.incendo.cloud.paper.util.sender.PlayerSource;
import org.jspecify.annotations.NullMarked;

@NullMarked
@SuppressWarnings("unused")
public class ToggleArmorCommand {

	@Command("togglearmor")
	@Permission("hidearmor.use")
	public void toggle(PlayerSource sender) {
		final Player player = sender.source();
		final ArmorUser user = HideArmor.INSTANCE.users().get(player);

		if (user == null) {
			return;
		}

		final long seconds = player.hasPermission("hidearmor.bypass_cooldown")
						   ? 0
						   : HideArmor.INSTANCE.users().cooldown(user);

		if (seconds > 0) {
			Messages.create(player)
					.id("cooldown")
					.placeholder("seconds", String.valueOf(seconds))
					.send();
			return;
		}

		final boolean hidden = HideArmor.INSTANCE.users().toggle(user);

		HideArmor.INSTANCE.refresher().refresh(player);

		Messages.create(player)
				.id(hidden ? "armor_hidden" : "armor_shown")
				.send();
	}
}