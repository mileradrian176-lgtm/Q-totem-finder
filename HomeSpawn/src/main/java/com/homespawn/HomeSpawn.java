package com.homespawn;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

@Mod(modid = "homespawn", name = "Home Spawn", version = "1.1.0",
        acceptedMinecraftVersions = "[1.11]", acceptableRemoteVersions = "*")
public class HomeSpawn {

    static final String DEFAULT = "home";
    static final int MAX_HOMES = 10;
    private static final String KEY = "homespawn_homes";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new HomeCommand(HomeCommand.SET));
        event.registerServerCommand(new HomeCommand(HomeCommand.GO));
        event.registerServerCommand(new HomeCommand(HomeCommand.DELETE));
        event.registerServerCommand(new HomeCommand(HomeCommand.LIST));
    }

    // The player's own saved data. It is kept after death.
    private static NBTTagCompound persisted(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        if (!data.hasKey(EntityPlayer.PERSISTED_NBT_TAG)) {
            data.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        }
        return data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }

    private static NBTTagCompound homes(EntityPlayer player) {
        NBTTagCompound p = persisted(player);
        if (!p.hasKey(KEY)) {
            p.setTag(KEY, new NBTTagCompound());
        }
        return p.getCompoundTag(KEY);
    }

    static String clean(String name) {
        String n = name.toLowerCase();
        return n.length() > 16 ? n.substring(0, 16) : n;
    }

    // 0 = saved, 1 = too many homes
    static int setHome(EntityPlayer player, String name) {
        NBTTagCompound all = homes(player);
        if (!all.hasKey(name) && all.getKeySet().size() >= MAX_HOMES) return 1;
        NBTTagCompound t = new NBTTagCompound();
        t.setDouble("x", player.posX);
        t.setDouble("y", player.posY);
        t.setDouble("z", player.posZ);
        t.setFloat("yaw", player.rotationYaw);
        t.setFloat("pitch", player.rotationPitch);
        t.setInteger("dim", player.dimension);
        all.setTag(name, t);
        return 0;
    }

    static boolean deleteHome(EntityPlayer player, String name) {
        NBTTagCompound all = homes(player);
        if (!all.hasKey(name)) return false;
        all.removeTag(name);
        return true;
    }

    static List<String> listHomes(EntityPlayer player) {
        List<String> names = new ArrayList<String>(homes(player).getKeySet());
        Collections.sort(names);
        return names;
    }

    // 0 = no such home, 1 = other dimension, 2 = teleported
    static int goHome(EntityPlayer player, String name) {
        NBTTagCompound all = homes(player);
        if (!all.hasKey(name)) return 0;
        NBTTagCompound h = all.getCompoundTag(name);
        if (h.getInteger("dim") != player.dimension) return 1;
        player.fallDistance = 0;
        player.rotationYaw = h.getFloat("yaw");
        player.rotationPitch = h.getFloat("pitch");
        player.setPositionAndUpdate(h.getDouble("x"), h.getDouble("y"), h.getDouble("z"));
        return 2;
    }

    // After dying, if the player has no bed, send them to the default home instead of the world spawn.
    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        EntityPlayer player = event.player;
        if (player.worldObj.isRemote) return;
        BlockPos bed = player.getBedLocation();
        if (bed != null) return;
        if (goHome(player, DEFAULT) == 2) {
            player.addChatMessage(new TextComponentString("Sent to your home."));
        }
    }
}
