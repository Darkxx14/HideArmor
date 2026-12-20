package com.rainbowsmp.hidearmor.listener.packet.impl;

import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerWindowItems;
import com.rainbowsmp.hidearmor.armor.concealment.ArmorConcealment;
import com.rainbowsmp.hidearmor.armor.slot.ArmorSlot;
import com.rainbowsmp.hidearmor.user.ArmorUser;
import java.util.ArrayList;
import java.util.List;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class WindowItems {

	public void handle(@NotNull PacketSendEvent event) {
		final ArmorUser user = ArmorConcealment.viewingOwn(event.getPlayer());

		if (user == null) {
			return;
		}

		final WrapperPlayServerWindowItems packet = new WrapperPlayServerWindowItems(event);

		if (packet.getWindowId() != 0) {
			return;
		}

		final List<ItemStack> items = new ArrayList<>(packet.getItems());
		boolean changed = false;

		for (int index = 0; index < items.size(); index++) {
			final ItemStack hidden = ArmorConcealment.conceal(user, ArmorSlot.fromMenu(index), items.get(index));

			if (hidden == null) {
				continue;
			}

			items.set(index, hidden);
			changed = true;
		}

		if (!changed) {
			return;
		}

		packet.setItems(items);
		event.markForReEncode(true);
	}
}