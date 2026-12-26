package io.papermc.paper.transforms.net.minecraft.network.protocol.handshake;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientIntentionPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ClientIntentionPacket/<init>(FriendlyByteBuf)", "tail ClientIntentionPacket/<init>(FriendlyByteBuf)", """
                this(buffer.readVarInt(), buffer.readUtf(Short.MAX_VALUE), buffer.readUnsignedShort(), ClientIntent.byId(buffer.readVarInt())); // Spigot - increase max hostName length
        """);
    }
}
