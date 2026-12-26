package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderMob implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.18.2 {
            "after PathfinderMob/<init>(EntityType<? extends PathfinderMob>, Level)",
            //?} else {
            /*"head PathfinderMob",
            *///?}
            """

            public org.bukkit.craftbukkit.entity.CraftCreature getBukkitCreature() { return (org.bukkit.craftbukkit.entity.CraftCreature) super.getBukkitEntity(); } // Paper
            public BlockPos movingTarget = null; public BlockPos getMovingTarget() { return movingTarget; } // Paper
        """);
        source.replace("after PathfinderMob/tickLeash()/instance_of", "tail PathfinderMob/tickLeash()/block [4/7]", """
                        if (f > entity.level.paperConfig.maxLeashDistance) { // Paper
                            // Paper start - drop leash variable
                            EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), EntityUnleashEvent.UnleashReason.DISTANCE, true);
                            if (!event.callEvent()) { return; }
                            this.dropLeash(true, event.isDropLeash());
                            // Paper end
        """);
        source.replace("after PathfinderMob/tickLeash()/call onLeashDistance", "before PathfinderMob/tickLeash()/call disableControlFlag", """
                    if (f > entity.level.paperConfig.maxLeashDistance) { // Paper
                        // Paper start - drop leash variable
                        EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), EntityUnleashEvent.UnleashReason.DISTANCE, true);
                        if (!event.callEvent()) return;
                        this.dropLeash(true, event.isDropLeash());
                        // Paper end
        """);
    }
}
