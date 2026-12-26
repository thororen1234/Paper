package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandBan implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CommandBan/a(CommandListenerWrapper, Collection<GameProfile>, IChatBaseComponent)/not_equal_to", "after CommandBan/a(CommandListenerWrapper, Collection<GameProfile>, IChatBaseComponent)/call disconnect", """
                            entityplayer.playerConnection.disconnect(new ChatMessage("multiplayer.disconnect.banned"), org.bukkit.event.player.PlayerKickEvent.Cause.BANNED); // Paper - kick event cause
        """);
    }
}
