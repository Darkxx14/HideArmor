package com.rainbowsmp.hidearmor.armor.slot;

import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum ArmorSlot {

	HELMET("_helmet", EquipmentSlot.HELMET, org.bukkit.inventory.EquipmentSlot.HEAD),
	CHESTPLATE("_chestplate", EquipmentSlot.CHEST_PLATE, org.bukkit.inventory.EquipmentSlot.CHEST),
	LEGGINGS("_leggings", EquipmentSlot.LEGGINGS, org.bukkit.inventory.EquipmentSlot.LEGS),
	BOOTS("_boots", EquipmentSlot.BOOTS, org.bukkit.inventory.EquipmentSlot.FEET);

	private static final ArmorSlot[] VALUES = values();
	private static final int FIRST_MENU_SLOT = 5;
	private static final int HELMET_INVENTORY_SLOT = 39;

	private final String suffix;
	private final EquipmentSlot packetSlot;
	private final org.bukkit.inventory.EquipmentSlot bukkitSlot;

	public int inventorySlot() {
		return HELMET_INVENTORY_SLOT - ordinal();
	}

	public static @Nullable ArmorSlot fromMenu(int slot) {
		return at(slot - FIRST_MENU_SLOT);
	}

	public static @Nullable ArmorSlot fromInventory(int slot) {
		return at(HELMET_INVENTORY_SLOT - slot);
	}

	public static @Nullable ArmorSlot fromPacket(@NotNull EquipmentSlot slot) {
		return switch (slot) {
			case HELMET -> HELMET;
			case CHEST_PLATE -> CHESTPLATE;
			case LEGGINGS -> LEGGINGS;
			case BOOTS -> BOOTS;
			default -> null;
		};
	}

	private static @Nullable ArmorSlot at(int index) {
		if (index < 0 || index >= VALUES.length) {
			return null;
		}

		return VALUES[index];
	}
}