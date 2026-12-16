package com.homespawn;

import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

public class HomeCommand extends CommandBase {

    static final int SET = 0, GO = 1, DELETE = 2, LIST = 3;

    private final int mode;

    public HomeCommand(int mode) {
        this.mode = mode;
    }

    @Override
    public String getCommandName() {
        switch (mode) {
            case SET: return "sethome";
            case DELETE: return "delhome";
            case LIST: return "homes";
            default: return "home";
        }
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return mode == LIST ? "/homes" : "/" + getCommandName() + " [name]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    // Anyone can use it, cheats do not need to be on.
    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return true;
    }

    private static void say(EntityPlayerMP p, String s) {
        p.addChatMessage(new TextComponentString(s));
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        String name = args.length > 0 ? HomeSpawn.clean(args[0]) : HomeSpawn.DEFAULT;

        if (mode == LIST) {
            List<String> names = HomeSpawn.listHomes(player);
            if (names.isEmpty()) {
                say(player, "You have no homes yet. Use /sethome [name].");
            } else {
                say(player, "Your homes: " + String.join(", ", names));
            }
        } else if (mode == SET) {
            if (HomeSpawn.setHome(player, name) == 1) {
                say(player, "You can only have " + HomeSpawn.MAX_HOMES + " homes. Use /delhome [name] first.");
            } else {
                say(player, "Home '" + name + "' set here. Use /home " + (name.equals(HomeSpawn.DEFAULT) ? "" : name) + " to come back.");
            }
        } else if (mode == DELETE) {
            if (HomeSpawn.deleteHome(player, name)) {
                say(player, "Home '" + name + "' deleted.");
            } else {
                say(player, "No home called '" + name + "'. Use /homes to see yours.");
            }
        } else {
            int r = HomeSpawn.goHome(player, name);
            if (r == 0) {
                say(player, "No home called '" + name + "'. Use /homes to see yours, or /sethome first.");
            } else if (r == 1) {
                say(player, "That home is in another dimension.");
            } else {
                say(player, "Welcome to '" + name + "'.");
            }
        }
    }
}
