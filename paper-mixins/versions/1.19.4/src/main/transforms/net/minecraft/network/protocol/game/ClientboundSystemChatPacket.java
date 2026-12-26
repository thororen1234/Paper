package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSystemChatPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ClientboundSystemChatPacket", "head ClientboundSystemChatPacket", """
        public record ClientboundSystemChatPacket(@javax.annotation.Nullable net.kyori.adventure.text.Component adventure$content, @javax.annotation.Nullable String content, boolean overlay) implements Packet<ClientGamePacketListener> { // Paper - Adventure
        """);
        source.insert("before ClientboundSystemChatPacket/<init>(Component, boolean)", """
            @io.papermc.paper.annotation.DoNotUse // Paper - No locale context
        """);
        source.replace("head ClientboundSystemChatPacket/<init>(Component, boolean)", "tail ClientboundSystemChatPacket/<init>(Component, boolean)", """
                this(null, Component.Serializer.toJson(content), overlay); // Paper - Adventure
        """);
        source.replace("head ClientboundSystemChatPacket/<init>(net.md_5.bungee.api.chat.BaseComponent[], boolean)", "tail ClientboundSystemChatPacket/<init>(net.md_5.bungee.api.chat.BaseComponent[], boolean)", """
                this(null, improveBungeeComponentSerialization(content), overlay); // Paper - Adventure
        """);
        source.replace("after ClientboundSystemChatPacket/<init>(net.md_5.bungee.api.chat.BaseComponent[], boolean)", "before ClientboundSystemChatPacket/<init>(FriendlyByteBuf)", """
            // Spigot end
            // Paper start
            public ClientboundSystemChatPacket {
                com.google.common.base.Preconditions.checkArgument(!(adventure$content == null && content == null), "Component adventure$content and String (json) content cannot both be null");
            }

            public ClientboundSystemChatPacket(net.kyori.adventure.text.Component content, boolean overlay) {
                this(content, null, overlay);
            }

            private static String improveBungeeComponentSerialization(net.md_5.bungee.api.chat.BaseComponent[] content) {
                if (content.length == 1) {
                    return net.md_5.bungee.chat.ComponentSerializer.toString(content[0]);
                } else {
                    return net.md_5.bungee.chat.ComponentSerializer.toString(content);
                }
            }
            // Paper end

        """);
        source.replace("head ClientboundSystemChatPacket/<init>(FriendlyByteBuf)", "tail ClientboundSystemChatPacket/<init>(FriendlyByteBuf)", """
                this(null, io.papermc.paper.adventure.PaperAdventure.asJsonString(buf.readComponent(), buf.adventure$locale), buf.readBoolean()); // Paper - Adventure
        """);
        source.insert("after ClientboundSystemChatPacket/write(FriendlyByteBuf)/buf", """
                // Paper start
                if (this.adventure$content != null) {
                    buf.writeComponent(this.adventure$content);
                } else if (this.content != null) {
        """);
        source.insert("after ClientboundSystemChatPacket/write(FriendlyByteBuf)/int_literal", """
                } else {
                    throw new IllegalArgumentException("Must supply either adventure component or string json content");
                }
                // Paper end
        """);
    }
}
