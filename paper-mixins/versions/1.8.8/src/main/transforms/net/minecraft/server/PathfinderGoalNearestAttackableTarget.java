package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalNearestAttackableTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PathfinderGoalNearestAttackableTarget/b", "after PathfinderGoalNearestAttackableTarget/c", """
            protected Predicate c;
        """);
        source.replace("head PathfinderGoalNearestAttackableTarget/<init>(EntityCreature, Class<T>, int, boolean, boolean, Predicate<? super T>)/anonymous/apply(Object)", "tail PathfinderGoalNearestAttackableTarget/<init>(EntityCreature, Class<T>, int, boolean, boolean, Predicate<? super T>)/anonymous/apply(Object)", """
                        return this.a((T) object); // CraftBukkit - fix decompile error
        """);
        source.replace("head PathfinderGoalNearestAttackableTarget/c()", "before PathfinderGoalNearestAttackableTarget/c()/call c", """
                this.e.setGoalTarget(this.d, d instanceof EntityPlayer ? org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER : org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_ENTITY, true); // Craftbukkit - reason
        """);
        source.replace("before PathfinderGoalNearestAttackableTarget/DistanceComparator/compare(Object, Object)", "head PathfinderGoalNearestAttackableTarget/DistanceComparator/compare(Object, Object)", """
                public int compare(Entity object, Entity object1) { // CraftBukkit - fix decompile error
        """);
    }
}
