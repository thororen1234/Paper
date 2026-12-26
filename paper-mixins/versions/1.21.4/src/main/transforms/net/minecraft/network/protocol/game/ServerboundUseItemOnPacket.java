package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerboundUseItemOnPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerboundUseItemOnPacket/sequence", """
            public long timestamp; // Spigot
        """);
        source.insert("head ServerboundUseItemOnPacket/<init>(FriendlyByteBuf)", """
                this.timestamp = System.currentTimeMillis(); // Spigot
        """);
    }
}
