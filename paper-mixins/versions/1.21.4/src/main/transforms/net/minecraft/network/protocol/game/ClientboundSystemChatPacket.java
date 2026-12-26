package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSystemChatPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ClientboundSystemChatPacket/STREAM_CODEC", """
            // Spigot start
            public ClientboundSystemChatPacket(net.md_5.bungee.api.chat.BaseComponent[] content, boolean overlay) {
                this(org.bukkit.craftbukkit.util.CraftChatMessage.fromJSON(net.md_5.bungee.chat.ComponentSerializer.toString(content)), overlay);
            }
            // Spigot end
            // Paper start
            public ClientboundSystemChatPacket(net.kyori.adventure.text.Component content, boolean overlay) {
                this(io.papermc.paper.adventure.PaperAdventure.asVanilla(content), overlay);
            }
            // Paper end
        """);
    }
}
