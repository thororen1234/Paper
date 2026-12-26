package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSetPlayerTeamPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ClientboundSetPlayerTeamPacket/<init>(String, int, Optional<ClientboundSetPlayerTeamPacket.Parameters>, Collection<String>)", """
            // Paper start - Multiple Entries with Scoreboards
            public static ClientboundSetPlayerTeamPacket createMultiplePlayerPacket(PlayerTeam team, Collection<String> players, ClientboundSetPlayerTeamPacket.Action operation) {
                return new ClientboundSetPlayerTeamPacket(team.getName(), operation == ClientboundSetPlayerTeamPacket.Action.ADD ? 3 : 4, Optional.empty(), players);
            }
            // Paper end - Multiple Entries with Scoreboards
        """);
        source.replace("ClientboundSetPlayerTeamPacket/Parameters/write(RegistryFriendlyByteBuf)/access collisionRule", """
                    buffer.writeUtf(!io.papermc.paper.configuration.GlobalConfiguration.get().collisions.enablePlayerCollisions ? PlayerTeam.CollisionRule.NEVER.name : this.collisionRule); // Paper - Configurable player collision
        """);
    }
}
