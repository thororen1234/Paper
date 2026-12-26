package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MessageSignature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MessageSignature/call xmap", """
            public net.kyori.adventure.chat.SignedMessage.Signature adventure() { return net.kyori.adventure.chat.SignedMessage.signature(this.bytes); } // Paper - adventure; support signed messages
        """);
    }
}
