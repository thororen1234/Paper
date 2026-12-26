package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerboundUseItemPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerboundUseItemPacket/xRot", """
            public long timestamp; // Spigot
        """);
        source.insert("head ServerboundUseItemPacket/<init>(FriendlyByteBuf)", """
                this.timestamp = System.currentTimeMillis(); // Spigot
        """);
    }
}
