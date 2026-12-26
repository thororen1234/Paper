package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TeleportCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after TeleportCommand/performTeleport(CommandSourceStack, Entity, ServerLevel, double, double, double, Set<RelativeMovement>, float, float, TeleportCommand.LookAt)/call callEvent", "before TeleportCommand/performTeleport(CommandSourceStack, Entity, ServerLevel, double, double, double, Set<RelativeMovement>, float, float, TeleportCommand.LookAt)/return", """
                        if (event.isCancelled() || event.getTo() == null) { // Paper
        """);
        source.insert("after TeleportCommand/performTeleport(CommandSourceStack, Entity, ServerLevel, double, double, double, Set<RelativeMovement>, float, float, TeleportCommand.LookAt)/if [3/8]", """
                        to = event.getTo(); // Paper - actually track new location
        """);
    }
}
