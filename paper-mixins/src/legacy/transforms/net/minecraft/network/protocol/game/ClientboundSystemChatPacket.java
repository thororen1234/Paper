package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSystemChatPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.20.6 {
            "after ClientboundSystemChatPacket/<init>(net.md_5.bungee.api.chat.BaseComponent[], boolean)", "before ClientboundSystemChatPacket/type()",
            //?} else {
            /*"after ClientboundSystemChatPacket/<init>(net.md_5.bungee.api.chat.BaseComponent[], boolean)", "before ClientboundSystemChatPacket/<init>(FriendlyByteBuf)",
            *///?}
            """
            // Spigot end
            // Paper start
            public ClientboundSystemChatPacket(net.kyori.adventure.text.Component content, boolean overlay) {
                this(io.papermc.paper.adventure.PaperAdventure.asVanilla(content), overlay);
            }
            // Paper end

        """);
    }
}
