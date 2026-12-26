package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSetPlayerTeamPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ClientboundSetPlayerTeamPacket/<init>(RegistryFriendlyByteBuf)", """
            // Paper start - Multiple Entries with Scoreboards
            public static ClientboundSetPlayerTeamPacket createMultiplePlayerPacket(PlayerTeam team, Collection<String> players, ClientboundSetPlayerTeamPacket.Action action) {
                return new ClientboundSetPlayerTeamPacket(team.getName(), action == ClientboundSetPlayerTeamPacket.Action.ADD ? METHOD_JOIN : METHOD_LEAVE, Optional.empty(), players);
            }
            // Paper end - Multiple Entries with Scoreboards

        """);
        source.insert("after ClientboundSetPlayerTeamPacket/Parameters/<init>(PlayerTeam)", """

                // Paper start
                @Override
                public Team.CollisionRule collisionRule() {
                    return !io.papermc.paper.configuration.GlobalConfiguration.get().collisions.enablePlayerCollisions ? PlayerTeam.CollisionRule.NEVER : this.collisionRule; // Paper - Configurable player collision
                }
                // Paper end
        """);
    }
}
