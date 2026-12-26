package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TeleportCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TeleportCommand/performTeleport(CommandSourceStack, Entity, ServerLevel, double, double, double, Set<ClientboundPlayerPositionPacket.RelativeArgument>, float, float, TeleportCommand.LookAt)/blockposition", """
                // Paper start - Don't allow teleport command to invalid locations
                if (x <= -30000000 || z <= -30000000 || x > 30000000 || z > 30000000 || y > 30000000 || y <= -30000000) { // Copy/pasta from BaseBlockPosition#isValidLocation
                    org.bukkit.Bukkit.getLogger().warning("Refused to teleport " + target.getScoreboardName() + " to " + x + ", " + y + ", " + z);
                    return;
                }
                // Paper end
        """);
    }
}
