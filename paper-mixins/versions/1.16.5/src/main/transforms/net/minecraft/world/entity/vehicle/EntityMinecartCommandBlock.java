package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMinecartCommandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail EntityMinecartCommandBlock/a", """

                // CraftBukkit start
                @Override
                public org.bukkit.command.CommandSender getBukkitSender(CommandListenerWrapper wrapper) {
                    return (org.bukkit.craftbukkit.entity.CraftMinecartCommand) EntityMinecartCommandBlock.this.getBukkitEntity();
                }
                // CraftBukkit end
        """);
    }
}
