package com.rainbowsmp.hidearmor.command;

import com.rainbowsmp.hidearmor.HideArmor;
import com.rainbowsmp.hidearmor.util.message.Messages;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;
import org.incendo.cloud.paper.util.sender.Source;
import org.jspecify.annotations.NullMarked;

@NullMarked
@SuppressWarnings("unused")
public class ReloadCommand {

	@Command("hidearmor reload")
	@Permission("hidearmor.reload")
	public void reload(Source sender) {
		final long start = System.currentTimeMillis();

		HideArmor.INSTANCE.reload();

		Messages.create(sender.source())
				.id("reloaded")
				.placeholder(
						"time_taken",
						String.valueOf(System.currentTimeMillis() - start)
				)
				.send();
	}
}