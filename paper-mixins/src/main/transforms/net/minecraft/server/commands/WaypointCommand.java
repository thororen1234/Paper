package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WaypointCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WaypointCommand/mutateIcon(CommandSourceStack, WaypointTransmitter, Consumer<Waypoint.Icon>)/call getLevel", """
                ServerLevel level = (waypoint instanceof LivingEntity livingEntity) ? (ServerLevel) livingEntity.level() : source.getLevel(); // Paper - MC-300685 use level of waypoint if it's a living entity for broadcast
        """);
    }
}
