package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CommandList/a(CommandListenerWrapper, Function<EntityPlayer, IChatBaseComponent>)/list", """
                // CraftBukkit start
                if (commandlistenerwrapper.getBukkitSender() instanceof org.bukkit.entity.Player) {
                    org.bukkit.entity.Player sender = (org.bukkit.entity.Player) commandlistenerwrapper.getBukkitSender();
                    list = list.stream().filter((ep) -> sender.canSee(ep.getBukkitEntity())).collect(java.util.stream.Collectors.toList());
                }
                // CraftBukkit end
        """);
    }
}
