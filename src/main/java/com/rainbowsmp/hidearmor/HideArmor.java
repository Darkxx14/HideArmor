package com.rainbowsmp.hidearmor;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerCommon;
import lombok.Getter;
import lombok.experimental.Accessors;
import com.rainbowsmp.hidearmor.command.internal.HideArmorCommandManager;
import com.rainbowsmp.hidearmor.config.ConfigType;
import com.rainbowsmp.hidearmor.config.Settings;
import com.rainbowsmp.hidearmor.config.registry.ConfigRegistry;
import com.rainbowsmp.hidearmor.hook.impl.PlaceholderAPIHook;
import com.rainbowsmp.hidearmor.listener.bukkit.ArmorStateListener;
import com.rainbowsmp.hidearmor.listener.bukkit.PlayerConnectionListener;
import com.rainbowsmp.hidearmor.listener.packet.ArmorPacketListener;
import com.rainbowsmp.hidearmor.user.visibility.ArmorRefresher;
import com.rainbowsmp.hidearmor.user.manager.ArmorUserManager;
import com.rainbowsmp.hidearmor.util.logger.HideArmorLogger;
import com.rainbowsmp.hidearmor.util.message.Messages;
import org.jetbrains.annotations.NotNull;

@Getter
@Accessors(fluent = true)
public enum HideArmor {

	INSTANCE;

	private HideArmorPlugin plugin;
	private ConfigRegistry config;
	private volatile Settings settings;
	private ArmorUserManager users;
	private ArmorRefresher refresher;
	private PacketListenerCommon packetListener;

	public void start(@NotNull HideArmorPlugin plugin) {
		this.plugin = plugin;

		HideArmorLogger.load(plugin.getSLF4JLogger());

		this.config = ConfigRegistry.load(plugin);
		Messages.load(this.config);
		this.settings = Settings.load(this.config.get(ConfigType.CONFIGURATION));
		this.users = new ArmorUserManager(plugin);
		this.refresher = new ArmorRefresher(plugin, this.users);

		PlayerConnectionListener.register(plugin);
		ArmorStateListener.register(plugin);
		this.packetListener = ArmorPacketListener.register();

		HideArmorCommandManager.of(plugin);

		// hlo papi <3
		if (!this.plugin.getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
			return;
		}

		new PlaceholderAPIHook().register();

		plugin.getServer()
				.getOnlinePlayers()
				.forEach(player -> {
					this.users.load(player);
					this.refresher.refresh(player);
				});
	}

	public void shutdown() {
		if (this.packetListener == null) {
			return;
		}

		PacketEvents.getAPI()
				.getEventManager()
				.unregisterListener(this.packetListener);

		refreshAll();
	}

	public void reload() {
		this.config.reloadAll();
		this.settings = Settings.load(this.config.get(ConfigType.CONFIGURATION));
		refreshAll();
	}

	private void refreshAll() {
		this.plugin.getServer()
				.getOnlinePlayers()
				.forEach(this.refresher::refresh);
	}
}