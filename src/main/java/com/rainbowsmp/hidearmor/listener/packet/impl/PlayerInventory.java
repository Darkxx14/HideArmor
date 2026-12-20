package com.rainbowsmp.hidearmor.listener.packet.impl;

import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetPlayerInventory;
import com.rainbowsmp.hidearmor.armor.concealment.ArmorConcealment;
import com.rainbowsmp.hidearmor.armor.slot.ArmorSlot;
import com.rainbowsmp.hidearmor.user.ArmorUser;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class PlayerInventory {

	public void handle(@NotNull PacketSendEvent event) {
		final ArmorUser user = ArmorConcealment.viewingOwn(event.getPlayer());

		if (user == null) {
			return;
		}

		final WrapperPlayServerSetPlayerInventory packet = new WrapperPlayServerSetPlayerInventory(event);
		final ItemStack hidden = ArmorConcealment.conceal(user, ArmorSlot.fromInventory(packet.getSlot()), packet.getStack());

		if (hidden == null) {
			return;
		}

		packet.setStack(hidden);
		event.markForReEncode(true);
	}
}