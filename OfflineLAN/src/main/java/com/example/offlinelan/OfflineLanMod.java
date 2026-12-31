package com.example.offlinelan;

import net.minecraft.client.Minecraft;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Client-side LAN connection diagnostics for Minecraft 1.14.4 / Forge 28.
 * Reports connection type and the remote endpoint after joining a world.
 * It never changes authentication or server online-mode settings.
 */
@Mod(OfflineLanMod.MOD_ID)
public final class OfflineLanMod {
    public static final String MOD_ID = "offlinelan";
    private static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public OfflineLanMod() {
        LOGGER.info("OfflineLAN diagnostics loaded.");
    }

    @EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.FORGE)
    public static final class ClientEvents {
        private static Object lastPlayer;

        private ClientEvents() {
        }

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }

            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null || minecraft.world == null) {
                lastPlayer = null;
                return;
            }

            if (lastPlayer == minecraft.player) {
                return;
            }
            lastPlayer = minecraft.player;

            String connectionType = minecraft.getIntegratedServer() != null
                    ? "Single-player / integrated server"
                    : "Multiplayer";

            String endpoint = "not available";
            try {
                if (minecraft.getConnection() != null
                        && minecraft.getConnection().getNetworkManager() != null
                        && minecraft.getConnection().getNetworkManager().getRemoteAddress() != null) {
                    endpoint = String.valueOf(
                            minecraft.getConnection().getNetworkManager().getRemoteAddress());
                }
            } catch (RuntimeException exception) {
                LOGGER.debug("Could not read the remote endpoint", exception);
            }

            minecraft.player.sendMessage(new StringTextComponent(
                    "[OfflineLAN] Connected: " + connectionType));
            minecraft.player.sendMessage(new StringTextComponent(
                    "[OfflineLAN] Remote endpoint: " + endpoint));
            minecraft.player.sendMessage(new StringTextComponent(
                    "[OfflineLAN] Both players should use compatible Minecraft/Forge versions and the same LAN."));
            LOGGER.info("Connection diagnostics: type={}, endpoint={}", connectionType, endpoint);
        }
    }
}
