package com.example.offlinelan;

import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Entry point for the OfflineLAN helper mod.
 *
 * This starter version confirms that the mod is loaded. It does not change
 * Minecraft's account authentication or server online-mode settings.
 */
@Mod(OfflineLanMod.MOD_ID)
public final class OfflineLanMod {
    public static final String MOD_ID = "offlinelan";
    private static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public OfflineLanMod() {
        LOGGER.info("OfflineLAN helper loaded.");
    }
}
