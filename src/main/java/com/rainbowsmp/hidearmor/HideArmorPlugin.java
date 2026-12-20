package com.rainbowsmp.hidearmor;

import org.bukkit.plugin.java.JavaPlugin;

public final class HideArmorPlugin extends JavaPlugin {

	@Override
	public void onEnable() {
		HideArmor.INSTANCE.start(this);
	}

	@Override
	public void onDisable() {
		HideArmor.INSTANCE.shutdown();
	}
}