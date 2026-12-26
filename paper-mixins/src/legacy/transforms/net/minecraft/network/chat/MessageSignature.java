package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MessageSignature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head MessageSignature", """
            public net.kyori.adventure.chat.SignedMessage.Signature adventure() { return () -> this.bytes; } // Paper - adventure; support signed messages
        """);
    }
}
