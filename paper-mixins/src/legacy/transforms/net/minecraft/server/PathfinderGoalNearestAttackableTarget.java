package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalNearestAttackableTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head PathfinderGoalNearestAttackableTarget/<init>(EntityCreature, Class<T>, int, boolean, boolean, Predicate<? super T>)/anonymous/apply(Object)", "tail PathfinderGoalNearestAttackableTarget/<init>(EntityCreature, Class<T>, int, boolean, boolean, Predicate<? super T>)/anonymous/apply(Object)", """
                        return this.a((T) object); // CraftBukkit - fix decompile error
        """);
        source.replace("after PathfinderGoalNearestAttackableTarget/a()/call sort", "after PathfinderGoalNearestAttackableTarget/a()/call get", """
                        this.d = (T) list.get(0); // CraftBukkit - fix decompile error
        """);
        source.replace("PathfinderGoalNearestAttackableTarget/a()/plus",
        //? if >= 1.11.2 {
            """
                    this.d = (T) this.e.world.a(this.e.locX, this.e.locY + (double) this.e.getHeadHeight(), this.e.locZ, this.i(), this.i(), new Function<EntityHuman, Double>() { // CraftBukkit - fix decompile error
        """);
        source.replace("head PathfinderGoalNearestAttackableTarget/a()/anonymous/apply(Object)", "head PathfinderGoalNearestAttackableTarget/a()/anonymous/apply(Object)/block", """
                        public Double apply(@Nullable EntityHuman object) { // CraftBukkit - fix decompile error
        """);
        //?} else if >= 1.10.2 {
        /*    """
                    this.d = (T) this.e.world.a(this.e.locX, this.e.locY + (double) this.e.getHeadHeight(), this.e.locZ, this.i(), this.i(), new Function<EntityHuman, Double>() { // CraftBukkit - fix decompile error
        """);
        source.replace("before PathfinderGoalNearestAttackableTarget/a()/anonymous/apply(Object)", "head PathfinderGoalNearestAttackableTarget/a()/anonymous/apply(Object)", """
                        public Double apply(EntityHuman object) { // CraftBukkit - fix decompile error
        """);
        *///?} else {
        /*    """
                    this.d = (T) this.e.world.a(this.e.locX, this.e.locY + (double) this.e.getHeadHeight(), this.e.locZ, this.f(), this.f(), new Function<EntityHuman, Double>() { // CraftBukkit - fix decompile error
        """);
        source.replace("before PathfinderGoalNearestAttackableTarget/a()/anonymous/apply(Object)", "head PathfinderGoalNearestAttackableTarget/a()/anonymous/apply(Object)", """
                        public Double apply(EntityHuman object) { // CraftBukkit - fix decompile error
        """);
        *///?}
        source.replace("tail PathfinderGoalNearestAttackableTarget/a()/anonymous", "after PathfinderGoalNearestAttackableTarget/a()/anonymous", """
                    }, (Predicate<EntityHuman>) this.c); // CraftBukkit - fix decompile error
        """);
        source.replace("head PathfinderGoalNearestAttackableTarget/c()", "before PathfinderGoalNearestAttackableTarget/c()/call c", """
                this.e.setGoalTarget(this.d, d instanceof EntityPlayer ? org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER : org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_ENTITY, true); // Craftbukkit - reason
        """);
        source.replace("before PathfinderGoalNearestAttackableTarget/DistanceComparator/compare(Object, Object)", "head PathfinderGoalNearestAttackableTarget/DistanceComparator/compare(Object, Object)", """
                public int compare(Entity object, Entity object1) { // CraftBukkit - fix decompile error
        """);
    }
}
