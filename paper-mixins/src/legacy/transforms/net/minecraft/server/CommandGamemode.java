package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandGamemode implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CommandGamemode/execute(MinecraftServer, ICommandListener, String[])/plus",
        //? if >= 1.10.2 {
            """
                    // CraftBukkit start - handle event cancelling the change
                    if (entityplayer.playerInteractManager.getGameMode() != enumgamemode) {
                        icommandlistener.sendMessage(new ChatComponentText("Failed to set the gamemode of '" + entityplayer.getName() + "'"));
                        return;
                    }
                    // CraftBukkit end
        """);
        //?} else {
        /*    """
                    // CraftBukkit start - handle event cancelling the change
                    if (entityplayer.playerInteractManager.getGameMode() != worldsettings_enumgamemode) {
                        icommandlistener.sendMessage(new ChatComponentText("Failed to set the gamemode of '" + entityplayer.getName() + "'"));
                        return;
                    }
                    // CraftBukkit end
        """);
        *///?}
        source.replace("head CommandGamemode/tabComplete(MinecraftServer, ICommandListener, String[], BlockPosition)", "tail CommandGamemode/tabComplete(MinecraftServer, ICommandListener, String[], BlockPosition)", """
                return astring.length == 1 ? a(astring, new String[] { "survival", "creative", "adventure", "spectator"}) : (astring.length == 2 ? a(astring, minecraftserver.getPlayers()) : Collections.<String>emptyList()); // CraftBukkit - decompile error
        """);
        source.insert("tail CommandGamemode", """

            // CraftBukkit start - fix decompiler error
            @Override
            public int compareTo(ICommand o) {
                return a((ICommand) o);
            }
            // CraftBukkit end
        """);
    }
}
