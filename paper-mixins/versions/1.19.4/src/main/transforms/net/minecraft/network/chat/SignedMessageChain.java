package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SignedMessageChain implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SignedMessageChain/decoder(ProfilePublicKey)/call verify", "tail SignedMessageChain/decoder(ProfilePublicKey)/block [6/8]", """
                            throw new SignedMessageChain.DecodeException(Component.translatable("multiplayer.disconnect.unsigned_chat"), true, org.bukkit.event.player.PlayerKickEvent.Cause.UNSIGNED_CHAT); // Paper - kick event causes
        """);
        source.insert("after SignedMessageChain/DecodeException/primitive_type", """
                public final org.bukkit.event.player.PlayerKickEvent.Cause kickCause; // Paper
        """);
        source.insert("head SignedMessageChain/DecodeException/<init>(Component, boolean)", """
                    // Paper start
                    this(message, shouldDisconnect, org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN);
                }
                public DecodeException(Component message, boolean shouldDisconnect, org.bukkit.event.player.PlayerKickEvent.Cause kickCause) {
                    // Paper end
        """);
        source.insert("tail SignedMessageChain/DecodeException/<init>(Component, boolean)", """
                    this.kickCause = kickCause; // Paper
        """);
    }
}
