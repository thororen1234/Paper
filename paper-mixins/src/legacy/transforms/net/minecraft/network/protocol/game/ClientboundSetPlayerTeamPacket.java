package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSetPlayerTeamPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.4 {
            "before ClientboundSetPlayerTeamPacket/<init>(String, int, Optional<ClientboundSetPlayerTeamPacket.Parameters>, Collection<String>)",
            //?} else {
            /*"before ClientboundSetPlayerTeamPacket/<init>(RegistryFriendlyByteBuf)",
            *///?}
            """
            // Paper start - Multiple Entries with Scoreboards
            public static ClientboundSetPlayerTeamPacket createMultiplePlayerPacket(PlayerTeam team, Collection<String> players, ClientboundSetPlayerTeamPacket.Action operation) {
                return new ClientboundSetPlayerTeamPacket(team.getName(), operation == ClientboundSetPlayerTeamPacket.Action.ADD ? 3 : 4, Optional.empty(), players);
            }
            // Paper end - Multiple Entries with Scoreboards
        """);
        //? if >= 1.21.4 {
        source.replace("ClientboundSetPlayerTeamPacket/Parameters/write(RegistryFriendlyByteBuf)/access collisionRule", """
                    buffer.writeUtf(!io.papermc.paper.configuration.GlobalConfiguration.get().collisions.enablePlayerCollisions ? PlayerTeam.CollisionRule.NEVER.name : this.collisionRule); // Paper - Configurable player collision
        """);
        //?} else if >= 1.21.3 {
        /*source.replace("ClientboundSetPlayerTeamPacket/Parameters/write(RegistryFriendlyByteBuf)/access collisionRule", """
                    buf.writeUtf(!io.papermc.paper.configuration.GlobalConfiguration.get().collisions.enablePlayerCollisions ? "never" : this.collisionRule); // Paper - Configurable player collision
        """);
        *///?} else {
        /*source.replace("before ClientboundSetPlayerTeamPacket/Parameters/write(RegistryFriendlyByteBuf)/access collisionRule", "before ClientboundSetPlayerTeamPacket/Parameters/write(RegistryFriendlyByteBuf)/call writeEnum", """
                    buf.writeUtf(!io.papermc.paper.configuration.GlobalConfiguration.get().collisions.enablePlayerCollisions ? "never" : this.collisionRule); // Paper - Configurable player collision
        """);
        *///?}
    }
}
