package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSetPlayerTeamPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ClientboundSetPlayerTeamPacket/createPlayerPacket(PlayerTeam, String, ClientboundSetPlayerTeamPacket.Action)", """

            // Paper start
            public static ClientboundSetPlayerTeamPacket createMultiplePlayerPacket(PlayerTeam team, Collection<String> players, ClientboundSetPlayerTeamPacket.Action operation) {
                return new ClientboundSetPlayerTeamPacket(team.getName(), operation == ClientboundSetPlayerTeamPacket.Action.ADD ? 3 : 4, Optional.empty(), players);
            }
            // Paper end
        """);
        source.replace("before ClientboundSetPlayerTeamPacket/Parameters/write(FriendlyByteBuf)/access collisionRule", "before ClientboundSetPlayerTeamPacket/Parameters/write(FriendlyByteBuf)/call writeEnum",
        //? if >= 1.19.4 {
            """
                    buf.writeUtf(!io.papermc.paper.configuration.GlobalConfiguration.get().collisions.enablePlayerCollisions ? "never" : this.collisionRule); // Paper
        """);
        //?} else {
        /*    """
                    buf.writeUtf(!com.destroystokyo.paper.PaperConfig.enablePlayerCollisions ? "never" : this.collisionRule); // Paper
        """);
        *///?}
    }
}
