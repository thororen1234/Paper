package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMinecartCommandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head EntityMinecartCommandBlock/anonymous", """
                {
                    this.sender = (org.bukkit.craftbukkit.entity.CraftMinecartCommand) EntityMinecartCommandBlock.this.getBukkitEntity(); // CraftBukkit - Set the sender
                }
        """);
    }
}
