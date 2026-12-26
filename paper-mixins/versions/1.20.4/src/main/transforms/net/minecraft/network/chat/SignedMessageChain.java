package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SignedMessageChain implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SignedMessageChain/decoder(ProfilePublicKey)/equal_to", "before SignedMessageChain/decoder(ProfilePublicKey)/call data", """
                        throw new SignedMessageChain.DecodeException(Component.translatable("chat.disabled.chain_broken"), false); // Paper - diff on change (if disconnects, need a new kick event cause)
        """);
        source.replace("after SignedMessageChain/decoder(ProfilePublicKey)/call data", "before SignedMessageChain/decoder(ProfilePublicKey)/call isBefore", """
                        throw new SignedMessageChain.DecodeException(Component.translatable("chat.disabled.expiredProfileKey"), false, org.bukkit.event.player.PlayerKickEvent.Cause.EXPIRED_PROFILE_PUBLIC_KEY); // Paper - kick event causes
        """);
        source.replace("after SignedMessageChain/decoder(ProfilePublicKey)/call isBefore", "tail SignedMessageChain/decoder(ProfilePublicKey)/block [5/9]", """
                        throw new SignedMessageChain.DecodeException(Component.translatable("multiplayer.disconnect.out_of_order_chat"), true, org.bukkit.event.player.PlayerKickEvent.Cause.OUT_OF_ORDER_CHAT); // Paper - kick event causes
        """);
        source.replace("after SignedMessageChain/decoder(ProfilePublicKey)/call verify", "tail SignedMessageChain/decoder(ProfilePublicKey)/block [7/9]", """
                            throw new SignedMessageChain.DecodeException(Component.translatable("multiplayer.disconnect.unsigned_chat"), true, org.bukkit.event.player.PlayerKickEvent.Cause.UNSIGNED_CHAT); // Paper - kick event causes
        """);
        source.insert("after SignedMessageChain/DecodeException/primitive_type", """
                public final org.bukkit.event.player.PlayerKickEvent.Cause kickCause; // Paper - kick event causes
        """);
        source.insert("head SignedMessageChain/DecodeException/<init>(Component, boolean)", """
                    // Paper start - kick event causes
                    this(message, shouldDisconnect, org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN);
                }
                public DecodeException(Component message, boolean shouldDisconnect, org.bukkit.event.player.PlayerKickEvent.Cause kickCause) {
                    // Paper end - kick event causes
        """);
        source.insert("tail SignedMessageChain/DecodeException/<init>(Component, boolean)", """
                    this.kickCause = kickCause; // Paper - kick event causes
        """);
    }
}
