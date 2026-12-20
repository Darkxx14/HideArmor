package com.rainbowsmp.hidearmor.util.packet;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetPlayerInventory;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import lombok.experimental.UtilityClass;
import com.rainbowsmp.hidearmor.armor.slot.ArmorSlot;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@UtilityClass
public class ArmorPackets {

	public void own(@NotNull Player player) {
		own(player, packet -> PacketEvents.getAPI()
				.getPlayerManager()
				.sendPacket(player, packet));
	}

	public void ownUnmodified(@NotNull Player player) {
		own(player, packet -> PacketEvents.getAPI()
				.getPlayerManager()
				.sendPacketSilently(player, packet));
	}

	public void viewers(@NotNull Player player) {
		for (final Player viewer : player.getTrackedBy()) {
			PacketEvents.getAPI()
					.getPlayerManager()
					.sendPacket(viewer, new WrapperPlayServerEntityEquipment(
							player.getEntityId(),
							equipment(player)
					));
		}
	}

	private void own(@NotNull Player player, @NotNull Consumer<PacketWrapper<?>> sender) {
		if (!player.isOnline()) {
			return;
		}

		for (final ArmorSlot slot : ArmorSlot.values()) {
			sender.accept(new WrapperPlayServerSetPlayerInventory(
					slot.inventorySlot(),
					convert(player.getInventory().getItem(slot.inventorySlot()))
			));
		}
	}

	private @NotNull List<Equipment> equipment(@NotNull Player player) {
		final List<Equipment> equipment = new ArrayList<>(4);

		for (final ArmorSlot slot : ArmorSlot.values()) {
			equipment.add(new Equipment(
					slot.packetSlot(),
					convert(player.getInventory().getItem(slot.bukkitSlot()))
			));
		}

		return equipment;
	}

	private @NotNull ItemStack convert(@Nullable org.bukkit.inventory.ItemStack item) {
		if (item == null || item.isEmpty()) {
			return ItemStack.EMPTY;
		}

		return SpigotConversionUtil.fromBukkitItemStack(item);
	}
}