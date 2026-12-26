package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalHorseTrap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head PathfinderGoalHorseTrap/e()", """
                if (!new com.destroystokyo.paper.event.entity.SkeletonHorseTrapEvent((org.bukkit.entity.SkeletonHorse) this.a.getBukkitEntity()).callEvent()) return; // Paper
        """);
        source.replace("after PathfinderGoalHorseTrap/e()/call setAgeRaw", "before PathfinderGoalHorseTrap/e()/entityskeleton", """
                ((WorldServer) this.a.world).strikeLightning(new EntityLightning(this.a.world, this.a.locX, this.a.locY, this.a.locZ, true), org.bukkit.event.weather.LightningStrikeEvent.Cause.TRAP); // CraftBukkit
        """);
        source.replace("PathfinderGoalHorseTrap/e()/use entityskeleton", """
                if (entityskeleton != null) entityskeleton.startRiding(this.a); // CraftBukkit
        """);
        source.insert("before PathfinderGoalHorseTrap/e()/entityskeleton1", """
                    if (entityhorseabstract == null) continue; // CraftBukkit
        """);
        source.replace("before PathfinderGoalHorseTrap/e()/use entityskeleton1", "before PathfinderGoalHorseTrap/e()/call f", """
                    if (entityskeleton1 != null) entityskeleton1.startRiding(entityhorseabstract); // CraftBukkit
        """);
        source.replace("head PathfinderGoalHorseTrap/a(DifficultyDamageScaler)", "after PathfinderGoalHorseTrap/a(DifficultyDamageScaler)/entityhorseskeleton", """
                EntityHorseSkeleton entityhorseskeleton = EntityTypes.SKELETON_HORSE.create(a.world); // Paper
        """);
        source.replace("after PathfinderGoalHorseTrap/a(DifficultyDamageScaler)/call setAgeRaw", "before PathfinderGoalHorseTrap/a(DifficultyDamageScaler)/return", """
                if (!entityhorseskeleton.world.addEntity(entityhorseskeleton, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.TRAP)) return null; // CraftBukkit
        """);
        source.replace("head PathfinderGoalHorseTrap/a(DifficultyDamageScaler, EntityHorseAbstract)", "after PathfinderGoalHorseTrap/a(DifficultyDamageScaler, EntityHorseAbstract)/entityskeleton", """
                EntitySkeleton entityskeleton = EntityTypes.SKELETON.create(entityhorseabstract.world); // Paper
        """);
        source.replace("before PathfinderGoalHorseTrap/a(DifficultyDamageScaler, EntityHorseAbstract)/call addEntity", "before PathfinderGoalHorseTrap/a(DifficultyDamageScaler, EntityHorseAbstract)/return", """
                if (!entityskeleton.world.addEntity(entityskeleton, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.JOCKEY)) return null; // CraftBukkit
        """);
    }
}
