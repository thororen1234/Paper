package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerboundCommandSuggestionPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ServerboundCommandSuggestionPacket/<init>(FriendlyByteBuf)/int_literal", "tail ServerboundCommandSuggestionPacket/<init>(FriendlyByteBuf)",
        //? if >= 1.21.4 {
            """
                this.command = buffer.readUtf(2048); // Paper
        """);
        //?} else if >= 1.20.4 {
        /*    """
                this.command = buf.readUtf(2048); // Paper
        """);
        *///?} else {
        /*    """
                this.command = buf.readUtf(2048);
        """);
        *///?}
    }
}
