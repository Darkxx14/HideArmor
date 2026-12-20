package com.rainbowsmp.hidearmor.armor.item;

import com.rainbowsmp.hidearmor.armor.slot.ArmorSlot;
import com.github.retrooper.packetevents.protocol.component.ComponentTypes;
import com.github.retrooper.packetevents.protocol.component.builtin.item.ItemEquippable;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.item.type.ItemType;
import com.github.retrooper.packetevents.protocol.item.type.ItemTypes;
import com.github.retrooper.packetevents.resources.ResourceLocation;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class ArmorItems {

	private final ResourceLocation INVISIBLE = new ResourceLocation("hidearmor", "invisible");

	public boolean armor(@NotNull ItemStack item, @NotNull ArmorSlot slot) {
		return !item.isEmpty() && item.getType().getName().getKey().endsWith(slot.suffix());
	}

	public boolean elytra(@NotNull ItemStack item, @NotNull ArmorSlot slot) {
		return slot == ArmorSlot.CHESTPLATE && !item.isEmpty() && item.getType() == ItemTypes.ELYTRA;
	}

	public @NotNull ItemStack invisible(@NotNull ItemStack item, @NotNull ArmorSlot slot) {
		final ItemStack copy = item.copy();

		copy.setComponent(ComponentTypes.EQUIPPABLE, equippable(item, slot));

		return copy;
	}

	private @NotNull ItemEquippable equippable(@NotNull ItemStack item, @NotNull ArmorSlot slot) {
		final ItemEquippable old = item.getComponent(ComponentTypes.EQUIPPABLE).orElseGet(() -> vanilla(slot));

		return new ItemEquippable(
				slot.packetSlot(),
				old.getEquipSound(),
				INVISIBLE,
				old.getCameraOverlay(),
				old.getAllowedEntities(),
				old.isDispensable(),
				old.isSwappable(),
				old.isDamageOnHurt(),
				old.isEquipOnInteract(),
				old.isCanBeSheared(),
				old.getShearingSound()
		);
	}

	// i love vanilla flavor <3
	private @NotNull ItemEquippable vanilla(@NotNull ArmorSlot slot) {
		final ItemType type = switch (slot) {
			case HELMET -> ItemTypes.IRON_HELMET;
			case CHESTPLATE -> ItemTypes.IRON_CHESTPLATE;
			case LEGGINGS -> ItemTypes.IRON_LEGGINGS;
			case BOOTS -> ItemTypes.IRON_BOOTS;
		};

		return ItemStack.builder()
				.type(type)
				.build()
				.getComponent(ComponentTypes.EQUIPPABLE)
				.orElseThrow();
	}
}