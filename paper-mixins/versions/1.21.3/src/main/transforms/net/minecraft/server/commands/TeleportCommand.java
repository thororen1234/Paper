package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TeleportCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TeleportCommand/performTeleport(CommandSourceStack, Entity, ServerLevel, double, double, double, Set<Relative>, float, float, LookAt)/call isCancelled", """
                        if (event.isCancelled() || event.getTo() == null) { // Paper
        """);
        source.insert("after TeleportCommand/performTeleport(CommandSourceStack, Entity, ServerLevel, double, double, double, Set<Relative>, float, float, LookAt)/if [3/8]", """
                        to = event.getTo(); // Paper - actually track new location
        """);
    }
}
