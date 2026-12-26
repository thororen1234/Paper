package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ListPlayersCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ListPlayersCommand/format(CommandSourceStack, Function<ServerPlayer, Component>)/call getPlayers", """
                // CraftBukkit start
                List<ServerPlayer> playersTemp = playerList.getPlayers();
                if (source.getBukkitSender() instanceof org.bukkit.entity.Player) {
                    org.bukkit.entity.Player sender = (org.bukkit.entity.Player) source.getBukkitSender();
                    playersTemp = playersTemp.stream().filter((ep) -> sender.canSee(ep.getBukkitEntity())).collect(java.util.stream.Collectors.toList());
                }
                final List<ServerPlayer> players = playersTemp;
                // CraftBukkit end
        """);
    }
}
