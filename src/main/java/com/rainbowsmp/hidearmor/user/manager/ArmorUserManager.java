package com.rainbowsmp.hidearmor.user.manager;

import com.rainbowsmp.hidearmor.HideArmor;
import com.rainbowsmp.hidearmor.user.ArmorUser;
import com.rainbowsmp.hidearmor.user.visibility.ArmorVisibility;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ArmorUserManager {

	private final NamespacedKey key;
	private final Map<Integer, ArmorUser> users = new ConcurrentHashMap<>();

	public ArmorUserManager(@NotNull Plugin plugin) {
		this.key = new NamespacedKey(plugin, "hidden");
	}

	public void load(@NotNull Player player) {
		final boolean hidden = player.getPersistentDataContainer()
				.getOrDefault(
						this.key,
						PersistentDataType.BOOLEAN,
						HideArmor.INSTANCE.settings().defaultHidden()
				);

		final ArmorUser user = new ArmorUser(player, hidden);

		ArmorVisibility.update(user);
		this.users.put(user.entityId(), user);
	}

	public void invalidate(@NotNull Player player) {
		this.users.remove(player.getEntityId());
	}

	public @Nullable ArmorUser get(int entityId) {
		return this.users.get(entityId);
	}

	public @Nullable ArmorUser get(@NotNull Player player) {
		return this.users.get(player.getEntityId());
	}

	public boolean toggle(@NotNull ArmorUser user) {
		user.hidden(!user.hidden());
		user.player()
				.getPersistentDataContainer()
				.set(this.key, PersistentDataType.BOOLEAN, user.hidden());

		return user.hidden();
	}

	public long cooldown(@NotNull ArmorUser user) {
		final long now = System.nanoTime();
		final long remaining = user.nextToggleAt() - now;

		if (remaining > 0) {
			return TimeUnit.NANOSECONDS.toSeconds(remaining) + 1;
		}

		user.nextToggleAt(now + TimeUnit.SECONDS.toNanos(HideArmor.INSTANCE.settings().cooldownSeconds()));

		return 0;
	}
}