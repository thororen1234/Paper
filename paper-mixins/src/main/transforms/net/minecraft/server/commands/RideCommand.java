package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RideCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RideCommand/mount(CommandSourceStack, Entity, Entity)/call is", """
                if (vehicle.is(EntityTypes.PLAYER) && !io.papermc.paper.configuration.GlobalConfiguration.get().commands.rideCommandAllowPlayerAsVehicle) { // Paper - allow player as vehicle
        """);
    }
}
