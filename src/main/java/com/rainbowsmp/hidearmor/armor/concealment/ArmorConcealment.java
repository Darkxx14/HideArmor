package com.rainbowsmp.hidearmor.armor.concealment;

import com.rainbowsmp.hidearmor.armor.item.ArmorItems;
import com.rainbowsmp.hidearmor.armor.slot.ArmorSlot;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.rainbowsmp.hidearmor.HideArmor;
import com.rainbowsmp.hidearmor.user.ArmorUser;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@UtilityClass
public class ArmorConcealment {

	public @Nullable ItemStack conceal(@NotNull ArmorUser user, @Nullable ArmorSlot slot, @NotNull ItemStack item) {
		if (slot == null) {
			return null;
		}

		final boolean concealed = ArmorItems.elytra(item, slot)
								? user.concealElytra()
								: user.concealArmor() && ArmorItems.armor(item, slot);

		return concealed ? ArmorItems.invisible(item, slot) : null;
	}

	public @Nullable ArmorUser viewingOwn(@Nullable Player player) {
		if (player == null || !HideArmor.INSTANCE.settings().hideFromSelf()) {
			return null;
		}

		final ArmorUser user = HideArmor.INSTANCE.users().get(player);

		return user != null && user.concealArmor() ? user : null;
	}
}