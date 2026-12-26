package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySkeletonAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.15.2 {
            "before EntitySkeletonAbstract/a(EntityLiving, float)/divide",
            //?} else {
            /*"after EntitySkeletonAbstract/a(EntityLiving, float)/call shoot",
            *///?}
            """
                // CraftBukkit start
                org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(this, this.getItemInMainHand(), this.getItemInOffHand(), entityarrow, 0.8F); // Paper
                if (event.isCancelled()) {
                    event.getProjectile().remove();
                    return;
                }

                if (event.getProjectile() == entityarrow.getBukkitEntity()) {
                    world.addEntity(entityarrow);
                }
                // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.15.2 {
            "after EntitySkeletonAbstract/a(EntityLiving, float)/divide", "tail EntitySkeletonAbstract/a(EntityLiving, float)",
            //?} else {
            /*"after EntitySkeletonAbstract/a(EntityLiving, float)/call nextFloat", "tail EntitySkeletonAbstract/a(EntityLiving, float)",
            *///?}
            """
                // this.world.addEntity(entityarrow); // CraftBukkit - moved up
        """);
    }
}
