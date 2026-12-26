package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundChatPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.18.2 {
        source.insert("before ClientboundChatPacket/message",
        //?} else {
        /*source.replace("head ClientboundChatPacket", "before ClientboundChatPacket/message",
        *///?}
            """
            private static final int MAX_LENGTH = Short.MAX_VALUE * 8 + 8; // Paper
        """);
        source.insert("after ClientboundChatPacket/message", """
            public net.kyori.adventure.text.Component adventure$message; // Paper
        """);
        source.replace(
            //? if >= 1.18.2 {
            "after ClientboundChatPacket/<init>(Component, ChatType, UUID)/use type", "tail ClientboundChatPacket/<init>(Component, ChatType, UUID)",
            //?} else {
            /*"after ClientboundChatPacket/<init>(Component, ChatType, UUID)/access type", "tail ClientboundChatPacket/<init>(Component, ChatType, UUID)",
            *///?}
            """
                this.sender = sender != null ? sender : net.minecraft.Util.NIL_UUID;
        """);
        source.insert("after ClientboundChatPacket/write(FriendlyByteBuf)/buf", """
                // Paper start
                if (this.adventure$message != null) {
                    buf.writeComponent(this.adventure$message);
                } else
                // Paper end
        """);
        source.replace("after ClientboundChatPacket/write(FriendlyByteBuf)/not_equal_to", "after ClientboundChatPacket/write(FriendlyByteBuf)/call writeUtf", """
                    // buf.writeUtf(net.md_5.bungee.chat.ComponentSerializer.toString(components)); // Paper - comment, replaced with below
                    // Paper start - don't nest if we don't need to so that we can preserve formatting
                    if (this.components.length == 1) {
                        buf.writeUtf(net.md_5.bungee.chat.ComponentSerializer.toString(this.components[0]), MAX_LENGTH); // Paper - use proper max length
                    } else {
                        buf.writeUtf(net.md_5.bungee.chat.ComponentSerializer.toString(this.components), MAX_LENGTH); // Paper - use proper max length
                    }
                    // Paper end
        """);
    }
}
