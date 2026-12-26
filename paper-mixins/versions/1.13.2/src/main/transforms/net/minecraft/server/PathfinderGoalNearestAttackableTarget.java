package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalNearestAttackableTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PathfinderGoalNearestAttackableTarget/a()/call sort", "after PathfinderGoalNearestAttackableTarget/a()/call get", """
                        this.d = (T) list.get(0); // CraftBukkit - fix decompile error
        """);
        source.replace("PathfinderGoalNearestAttackableTarget/a()/plus", """
                    this.d = (T) this.e.world.a(this.e.locX, this.e.locY + (double) this.e.getHeadHeight(), this.e.locZ, this.i(), this.i(), new Function<EntityHuman, Double>() { // CraftBukkit - fix decompile error
        """);
        source.replace("tail PathfinderGoalNearestAttackableTarget/a()/anonymous", "after PathfinderGoalNearestAttackableTarget/a()/anonymous", """
                    }, (Predicate<EntityHuman>) this.c); // CraftBukkit - fix decompile error
        """);
        source.replace("head PathfinderGoalNearestAttackableTarget/c()", "before PathfinderGoalNearestAttackableTarget/c()/call c", """
                this.e.setGoalTarget(this.d, d instanceof EntityPlayer ? org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER : org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_ENTITY, true); // Craftbukkit - reason
        """);
    }
}
