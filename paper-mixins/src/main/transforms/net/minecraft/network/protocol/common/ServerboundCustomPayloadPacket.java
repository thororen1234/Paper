package io.papermc.paper.transforms.net.minecraft.network.protocol.common;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerboundCustomPayloadPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 26.4.1 {
        source.replace("ServerboundCustomPayloadPacket/call make", """
                    id -> DiscardedPayload.codec(id, 32767),
                    java.util.Collections.emptyList() // CraftBukkit - treat all packets the same
        """);
        //?} else {
        /*source.replace("ServerboundCustomPayloadPacket/call make", "            java.util.Collections.emptyList() // CraftBukkit - treat all packets the same\n");
        *///?}
    }
}
