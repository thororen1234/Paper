package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityCreature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityCreature", """
        // CraftBukkit start
        import org.bukkit.event.entity.EntityUnleashEvent;
        // CraftBukkit end

        """);
        source.insert("head EntityCreature",
        //? if >= 1.15.2 {
            """

            public org.bukkit.craftbukkit.entity.CraftCreature getBukkitCreature() { return (org.bukkit.craftbukkit.entity.CraftCreature) super.getBukkitEntity(); } // Paper
            public BlockPosition movingTarget = null; public BlockPosition getMovingTarget() { return movingTarget; } // Paper
        """);
        source.insert("head EntityCreature/eh()/block [4/7]",
        //?} else {
        /*    """

            public org.bukkit.craftbukkit.entity.CraftCreature getBukkitCreature() { return (org.bukkit.craftbukkit.entity.CraftCreature) super.getBukkitEntity(); } // Paper
        """);
        source.insert("head EntityCreature/dM()/block [4/7]",
        *///?}
            """
                            this.world.getServer().getPluginManager().callEvent(new EntityUnleashEvent(this.getBukkitEntity(), EntityUnleashEvent.UnleashReason.DISTANCE)); // CraftBukkit
        """);
        source.insert(
            //? if >= 1.15.2 {
            "head EntityCreature/eh()/block [5/7]",
            //?} else {
            /*"head EntityCreature/dM()/block [5/7]",
            *///?}
            """
                        this.world.getServer().getPluginManager().callEvent(new EntityUnleashEvent(this.getBukkitEntity(), EntityUnleashEvent.UnleashReason.DISTANCE)); // CraftBukkit
        """);
    }
}
