package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MessageSignature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head MessageSignature", """
            public net.kyori.adventure.chat.SignedMessage.Signature adventure() { return () -> this.bytes; } // Paper
        """);
        source.replace("head MessageSignature/<init>(byte[])", "tail MessageSignature/<init>(byte[])", """
                Preconditions.checkState(bytes.length == 256, "Invalid message signature size"); // Paper - decompile fix
        """);
    }
}
