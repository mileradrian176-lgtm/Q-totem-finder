package com.homespawn;

import java.util.List;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.text.StringTextComponent;

public final class HomeCommand {
    private HomeCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(Commands.literal("sethome")
            .executes(ctx -> set(ctx.getSource(), HomeSpawn.DEFAULT))
            .then(Commands.argument("name", StringArgumentType.word())
                .executes(ctx -> set(ctx.getSource(), StringArgumentType.getString(ctx, "name")))));

        dispatcher.register(Commands.literal("home")
            .executes(ctx -> go(ctx.getSource(), HomeSpawn.DEFAULT))
            .then(Commands.argument("name", StringArgumentType.word())
                .executes(ctx -> go(ctx.getSource(), StringArgumentType.getString(ctx, "name")))));

        dispatcher.register(Commands.literal("delhome")
            .executes(ctx -> delete(ctx.getSource(), HomeSpawn.DEFAULT))
            .then(Commands.argument("name", StringArgumentType.word())
                .executes(ctx -> delete(ctx.getSource(), StringArgumentType.getString(ctx, "name")))));

        dispatcher.register(Commands.literal("homes")
            .executes(ctx -> list(ctx.getSource())));
    }

    private static PlayerEntity player(CommandSource source) {
        Entity entity = source.getEntity();
        if (!(entity instanceof PlayerEntity)) {
            source.sendErrorMessage(new StringTextComponent("This command can only be used by a player."));
            return null;
        }
        return (PlayerEntity) entity;
    }

    private static int set(CommandSource source, String rawName) {
        PlayerEntity p = player(source);
        if (p == null) return 0;
        String name = HomeSpawn.clean(rawName);
        if (HomeSpawn.setHome(p, name) == 1) {
            source.sendErrorMessage(new StringTextComponent("You can only have " + HomeSpawn.MAX_HOMES + " homes. Use /delhome [name] first."));
        } else {
            source.sendFeedback(new StringTextComponent("Home '" + name + "' set here."), false);
        }
        return 1;
    }

    private static int go(CommandSource source, String rawName) {
        PlayerEntity p = player(source);
        if (p == null) return 0;
        String name = HomeSpawn.clean(rawName);
        int result = HomeSpawn.goHome(p, name);
        if (result == 0) source.sendErrorMessage(new StringTextComponent("No home called '" + name + "'. Use /homes or /sethome first."));
        else if (result == 1) source.sendErrorMessage(new StringTextComponent("That home is in another dimension."));
        else source.sendFeedback(new StringTextComponent("Welcome to '" + name + "'."), false);
        return result == 2 ? 1 : 0;
    }

    private static int delete(CommandSource source, String rawName) {
        PlayerEntity p = player(source);
        if (p == null) return 0;
        String name = HomeSpawn.clean(rawName);
        if (HomeSpawn.deleteHome(p, name)) source.sendFeedback(new StringTextComponent("Home '" + name + "' deleted."), false);
        else source.sendErrorMessage(new StringTextComponent("No home called '" + name + "'. Use /homes to see yours."));
        return 1;
    }

    private static int list(CommandSource source) {
        PlayerEntity p = player(source);
        if (p == null) return 0;
        List<String> names = HomeSpawn.listHomes(p);
        if (names.isEmpty()) source.sendFeedback(new StringTextComponent("You have no homes yet. Use /sethome [name]."), false);
        else source.sendFeedback(new StringTextComponent("Your homes: " + String.join(", ", names)), false);
        return 1;
    }
}
