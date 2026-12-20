package com.rainbowsmp.hidearmor.util.logger;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

@UtilityClass
public class HideArmorLogger {

	private Logger logger;

	public void load(@NotNull Logger target) {
		logger = target;
	}

	public void info(@NotNull String message) {
		logger.info(message);
	}

	public void warn(@NotNull String message) {
		logger.warn(message);
	}
}