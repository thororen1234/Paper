package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TeleportCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TeleportCommand/performTeleport(CommandSourceStack, Entity, ServerLevel, double, double, double, Set<Relative>, float, float, LookAt)/call teleportTo", """
                if (victim.teleportTo(level, relativeOrAbsoluteX, relativeOrAbsoluteY, relativeOrAbsoluteZ, relatives, newYRot, newXRot, true, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.COMMAND)) { // Paper - teleport cause
        """);
    }
}
