package com.rainbowsmp.hidearmor.listener.packet;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketListenerCommon;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.rainbowsmp.hidearmor.listener.packet.impl.EntityEquipment;
import com.rainbowsmp.hidearmor.listener.packet.impl.PlayerInventory;
import com.rainbowsmp.hidearmor.listener.packet.impl.SetSlot;
import com.rainbowsmp.hidearmor.listener.packet.impl.WindowItems;
import org.jetbrains.annotations.NotNull;

public final class ArmorPacketListener implements PacketListener {

	public static @NotNull PacketListenerCommon register() {
		return PacketEvents.getAPI()
				.getEventManager()
				.registerListener(new ArmorPacketListener(), PacketListenerPriority.HIGH);
	}

	@Override
	public void onPacketSend(@NotNull PacketSendEvent event) {
		if (!(event.getPacketType() instanceof PacketType.Play.Server type)) {
			return;
		}

		switch (type) {
			case SET_SLOT -> SetSlot.handle(event);
			case WINDOW_ITEMS -> WindowItems.handle(event);
			case SET_PLAYER_INVENTORY -> PlayerInventory.handle(event);
			case ENTITY_EQUIPMENT -> EntityEquipment.handle(event);
			default -> {
				// :O
			}
		}
	}
}