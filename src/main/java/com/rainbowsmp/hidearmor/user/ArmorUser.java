package com.rainbowsmp.hidearmor.user;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@Getter
@Accessors(fluent = true)
public final class ArmorUser {

	private final Player player;
	private final int entityId;

	@Setter
	private volatile boolean hidden;
	@Setter
	private volatile boolean concealArmor;
	@Setter
	private volatile boolean concealElytra;

	@Setter
	private int refreshTick;
	@Setter
	private int ownRefreshTick;
	@Setter
	private long nextToggleAt = System.nanoTime();

	public ArmorUser(@NotNull Player player, boolean hidden) {
		this.player = player;
		this.entityId = player.getEntityId();
		this.hidden = hidden;
	}
}