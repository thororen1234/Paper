package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head TileEntityCommand/anonymous", """
                {
                    sender = new org.bukkit.craftbukkit.command.CraftBlockCommandSender(this); // CraftBukkit - add sender
                }
        """);
    }
}
