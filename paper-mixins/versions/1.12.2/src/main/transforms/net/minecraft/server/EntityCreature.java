package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityCreature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        // CraftBukkit start
        import org.bukkit.event.entity.EntityUnleashEvent;
        // CraftBukkit end
        """);
        source.insert("after EntityCreature/bw", """
            public BlockPosition movingTarget = null; public BlockPosition getMovingTarget() { return movingTarget; } // Paper
        """);
        source.insert("head EntityCreature/cZ()/block [4/7]", """
                            this.world.getServer().getPluginManager().callEvent(new EntityUnleashEvent(this.getBukkitEntity(), EntityUnleashEvent.UnleashReason.DISTANCE)); // CraftBukkit
        """);
        source.insert("head EntityCreature/cZ()/block [5/7]", """
                        this.world.getServer().getPluginManager().callEvent(new EntityUnleashEvent(this.getBukkitEntity(), EntityUnleashEvent.UnleashReason.DISTANCE)); // CraftBukkit
        """);
    }
}
