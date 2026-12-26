package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMinecartCommandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityMinecartCommandBlock/a", """
            public static final DataWatcherObject<String> a = DataWatcher.a(EntityMinecartCommandBlock.class, DataWatcherRegistry.d); // PAIL: private -> public
        """);
        source.insert("head EntityMinecartCommandBlock/anonymous", """
                {
                    this.sender = (org.bukkit.craftbukkit.entity.CraftMinecartCommand) EntityMinecartCommandBlock.this.getBukkitEntity(); // CraftBukkit - Set the sender
                }
        """);
    }
}
