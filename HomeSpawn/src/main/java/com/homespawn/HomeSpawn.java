package com.homespawn;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.dimension.DimensionType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod("homespawn")
public class HomeSpawn {
    static final String DEFAULT = "home";
    static final int MAX_HOMES = 10;
    static final String KEY = "homespawn_homes";

    public HomeSpawn() {
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.addListener(this::registerCommands);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        HomeCommand.register(event.getDispatcher());
    }

    private static CompoundNBT homes(PlayerEntity player) {
        CompoundNBT data = player.getPersistentData();
        if (!data.contains(KEY)) data.put(KEY, new CompoundNBT());
        return data.getCompound(KEY);
    }

    static String clean(String name) {
        String n = name.toLowerCase(java.util.Locale.ROOT);
        return n.length() > 16 ? n.substring(0, 16) : n;
    }

    private static String dimensionKey(PlayerEntity player) {
        return DimensionType.getKey(player.world.getDimension().getType()).toString();
    }

    static int setHome(PlayerEntity player, String name) {
        CompoundNBT all = homes(player);
        if (!all.contains(name) && all.keySet().size() >= MAX_HOMES) return 1;
        CompoundNBT h = new CompoundNBT();
        h.putDouble("x", player.posX);
        h.putDouble("y", player.posY);
        h.putDouble("z", player.posZ);
        h.putFloat("yaw", player.rotationYaw);
        h.putFloat("pitch", player.rotationPitch);
        h.putString("dimension", dimensionKey(player));
        all.put(name, h);
        return 0;
    }

    static boolean deleteHome(PlayerEntity player, String name) {
        CompoundNBT all = homes(player);
        if (!all.contains(name)) return false;
        all.remove(name);
        return true;
    }

    static List<String> listHomes(PlayerEntity player) {
        List<String> names = new ArrayList<String>(homes(player).keySet());
        Collections.sort(names);
        return names;
    }

    static int goHome(PlayerEntity player, String name) {
        CompoundNBT all = homes(player);
        if (!all.contains(name)) return 0;
        CompoundNBT h = all.getCompound(name);
        if (!h.getString("dimension").equals(dimensionKey(player))) return 1;
        player.fallDistance = 0;
        player.rotationYaw = h.getFloat("yaw");
        player.rotationPitch = h.getFloat("pitch");
        player.setPositionAndUpdate(h.getDouble("x"), h.getDouble("y"), h.getDouble("z"));
        return 2;
    }

    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        PlayerEntity player = event.getPlayer();
        if (player.world.isRemote) return;
        if (player.getBedPosition().isPresent()) return;
        if (goHome(player, DEFAULT) == 2) {
            player.sendMessage(new StringTextComponent("Sent to your home."));
        }
    }
}
