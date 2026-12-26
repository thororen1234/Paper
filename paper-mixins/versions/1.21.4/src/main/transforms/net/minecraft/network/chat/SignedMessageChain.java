package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SignedMessageChain implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SignedMessageChain/decoder(ProfilePublicKey)/anonymous/unpack(MessageSignature, SignedMessageBody)/access EXPIRED_PROFILE_KEY", """
                            throw new SignedMessageChain.DecodeException(SignedMessageChain.DecodeException.EXPIRED_PROFILE_KEY,  org.bukkit.event.player.PlayerKickEvent.Cause.EXPIRED_PROFILE_PUBLIC_KEY); // Paper - kick event causes
        """);
        source.replace("SignedMessageChain/decoder(ProfilePublicKey)/anonymous/unpack(MessageSignature, SignedMessageBody)/access OUT_OF_ORDER_CHAT", """
                                throw new SignedMessageChain.DecodeException(SignedMessageChain.DecodeException.OUT_OF_ORDER_CHAT, org.bukkit.event.player.PlayerKickEvent.Cause.OUT_OF_ORDER_CHAT); // Paper - kick event causes
        """);
        source.replace("before SignedMessageChain/DecodeException/<init>(Component)", "after SignedMessageChain/DecodeException/<init>(Component)/component", """
                // Paper start
                public final org.bukkit.event.player.PlayerKickEvent.Cause kickCause;
                public DecodeException(Component component, org.bukkit.event.player.PlayerKickEvent.Cause event) {
        """);
        source.insert("tail SignedMessageChain/DecodeException/<init>(Component)", """
                    this.kickCause = event;
                }
                // Paper end
                public DecodeException(Component component) {
                    this(component, org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN); // Paper
        """);
    }
}
