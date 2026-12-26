package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSetPlayerTeamPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ClientboundSetPlayerTeamPacket/Parameters/write(FriendlyByteBuf)/access collisionRule", "before ClientboundSetPlayerTeamPacket/Parameters/write(FriendlyByteBuf)/call writeEnum", """
                    buf.writeUtf(!com.destroystokyo.paper.PaperConfig.enablePlayerCollisions ? "never" : this.collisionRule); // Paper
        """);
    }
}
