package io.papermc.paper.transforms.net.minecraft.world.entity;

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
        source.insert("head EntityCreature", """

            public org.bukkit.craftbukkit.entity.CraftCreature getBukkitCreature() { return (org.bukkit.craftbukkit.entity.CraftCreature) super.getBukkitEntity(); } // Paper
            public BlockPosition movingTarget = null; public BlockPosition getMovingTarget() { return movingTarget; } // Paper
        """);
        source.replace("after EntityCreature/eA()/instance_of", "tail EntityCreature/eA()/block [4/7]", """
                        if (f > entity.world.paperConfig.maxLeashDistance) { // Paper
                            // Paper start - drop leash variable
                            EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), EntityUnleashEvent.UnleashReason.DISTANCE, true);
                            this.world.getServer().getPluginManager().callEvent(event); // CraftBukkit
                            this.unleash(true, event.isDropLeash());
                            // Paper end
        """);
        source.replace("after EntityCreature/eA()/call x", "before EntityCreature/eA()/call a [2/4]", """
                    if (f > entity.world.paperConfig.maxLeashDistance) { // Paper
                        // Paper start - drop leash variable
                        EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), EntityUnleashEvent.UnleashReason.DISTANCE, true);
                        this.world.getServer().getPluginManager().callEvent(event); // CraftBukkit
                        this.unleash(true, event.isDropLeash());
                        // Paper end
        """);
    }
}
