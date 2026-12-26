package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandGamemode implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CommandGamemode/execute(ICommandListener, String[])/assignment", """
                    // CraftBukkit start - handle event cancelling the change
                    if (entityplayer.playerInteractManager.getGameMode() != worldsettings_enumgamemode) {
                        icommandlistener.sendMessage(new ChatComponentText("Failed to set the gamemode of '" + entityplayer.getName() + "'"));
                        return;
                    }
                    // CraftBukkit end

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
