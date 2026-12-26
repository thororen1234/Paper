package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandGamerule implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.9.4 {
            "head CommandGamerule/execute(MinecraftServer, ICommandListener, String[])", "before CommandGamerule/execute(MinecraftServer, ICommandListener, String[])/s",
            //?} else {
            /*"head CommandGamerule/execute(ICommandListener, String[])", "before CommandGamerule/execute(ICommandListener, String[])/s",
            *///?}
            """
                GameRules gamerules = icommandlistener.getWorld().getGameRules(); // CraftBukkit - Use current world
        """);
        source.insert("tail CommandGamerule", """

            // CraftBukkit start - fix decompile error
            @Override
            public int compareTo(ICommand o) {
                return a((ICommand) o);
            }
            // CraftBukkit end
        """);
    }
}
