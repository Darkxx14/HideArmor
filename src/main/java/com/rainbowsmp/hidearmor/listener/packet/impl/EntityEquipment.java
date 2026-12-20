package com.rainbowsmp.hidearmor.listener.packet.impl;

import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import com.rainbowsmp.hidearmor.HideArmor;
import com.rainbowsmp.hidearmor.armor.concealment.ArmorConcealment;
import com.rainbowsmp.hidearmor.armor.slot.ArmorSlot;
import com.rainbowsmp.hidearmor.config.Settings;
import com.rainbowsmp.hidearmor.user.ArmorUser;
import java.util.ArrayList;
import java.util.List;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class EntityEquipment {

	public void handle(@NotNull PacketSendEvent event) {
		final WrapperPlayServerEntityEquipment packet = new WrapperPlayServerEntityEquipment(event);
		final ArmorUser wearer = HideArmor.INSTANCE.users().get(packet.getEntityId());

		if (wearer == null || !wearer.concealArmor()) {
			return;
		}

		final Player receiver = event.getPlayer();
		final boolean self = receiver != null && receiver.getEntityId() == wearer.entityId();
		final Settings settings = HideArmor.INSTANCE.settings();

		if (!(self ? settings.hideFromSelf() : settings.hideFromOthers())) {
			return;
		}

		final List<Equipment> equipment = new ArrayList<>(packet.getEquipment());
		boolean changed = false;

		for (int index = 0; index < equipment.size(); index++) {
			final Equipment entry = equipment.get(index);
			final ItemStack hidden = ArmorConcealment.conceal(wearer, ArmorSlot.fromPacket(entry.getSlot()), entry.getItem());

			if (hidden == null) {
				continue;
			}

			equipment.set(index, new Equipment(entry.getSlot(), self ? hidden : ItemStack.EMPTY));
			changed = true;
		}

		if (!changed) {
			return;
		}

		packet.setEquipment(equipment);
		event.markForReEncode(true);
	}
}