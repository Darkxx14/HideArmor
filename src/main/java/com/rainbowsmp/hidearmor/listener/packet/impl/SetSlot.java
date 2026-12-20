package com.rainbowsmp.hidearmor.listener.packet.impl;

import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetSlot;
import com.rainbowsmp.hidearmor.armor.concealment.ArmorConcealment;
import com.rainbowsmp.hidearmor.armor.slot.ArmorSlot;
import com.rainbowsmp.hidearmor.user.ArmorUser;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class SetSlot {

	public void handle(@NotNull PacketSendEvent event) {
		final ArmorUser user = ArmorConcealment.viewingOwn(event.getPlayer());

		if (user == null) {
			return;
		}

		final WrapperPlayServerSetSlot packet = new WrapperPlayServerSetSlot(event);

		if (packet.getWindowId() != 0) {
			return;
		}

		final ItemStack hidden = ArmorConcealment.conceal(user, ArmorSlot.fromMenu(packet.getSlot()), packet.getItem());

		if (hidden == null) {
			return;
		}

		packet.setItem(hidden);
		event.markForReEncode(true);
	}
}