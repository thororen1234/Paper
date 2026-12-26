package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpreadPlayersCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SpreadPlayersCommand/setPlayerPositions(Collection<? extends Entity>, ServerLevel, SpreadPlayersCommand.Position[], int, boolean)/boolean_literal", """
                        , org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.COMMAND // CraftBukkit - handle teleport reason
        """);
    }
}
