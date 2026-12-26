package io.papermc.paper.transforms.net.minecraft.network.protocol.handshake;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientIntentionPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 26.4.1 {
        source.replace("ClientIntentionPacket/call stringUtf8", "        ByteBufCodecs.stringUtf8(Short.MAX_VALUE), // Spigot - increase max hostName length\n");
        //?} else {
        /*source.replace("ClientIntentionPacket/<init>(FriendlyByteBuf)/call this", """
                this(input.readVarInt(), input.readUtf(Short.MAX_VALUE), input.readUnsignedShort(), ClientIntent.byId(input.readVarInt())); // Spigot - increase max hostName length
        """);
        *///?}
    }
}
