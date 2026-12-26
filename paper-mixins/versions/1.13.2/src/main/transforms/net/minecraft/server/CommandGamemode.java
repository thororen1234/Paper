package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandGamemode implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CommandGamemode/a(CommandContext<CommandListenerWrapper>, Collection<EntityPlayer>, EnumGamemode)/call getSource", """
                        // CraftBukkit start - handle event cancelling the change
                        if (entityplayer.playerInteractManager.getGameMode() != enumgamemode) {
                            commandcontext.getSource().sendFailureMessage(new ChatComponentText("Failed to set the gamemode of '" + entityplayer.getName() + "'"));
                            continue;
                        }
                        // CraftBukkit end
        """);
    }
}
