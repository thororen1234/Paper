package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandKick implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CommandKick/a(CommandListenerWrapper, Collection<EntityPlayer>, IChatBaseComponent)/call disconnect", "before CommandKick/a(CommandListenerWrapper, Collection<EntityPlayer>, IChatBaseComponent)/new_array", """
                    entityplayer.playerConnection.disconnect(ichatbasecomponent, org.bukkit.event.player.PlayerKickEvent.Cause.KICK_COMMAND); // Paper - kick event cause
        """);
    }
}
