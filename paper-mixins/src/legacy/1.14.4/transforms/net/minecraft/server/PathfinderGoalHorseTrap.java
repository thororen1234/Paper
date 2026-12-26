package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalHorseTrap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PathfinderGoalHorseTrap/e()/modifiers", """
                if (!new com.destroystokyo.paper.event.entity.SkeletonHorseTrapEvent((org.bukkit.entity.SkeletonHorse) this.a.getBukkitEntity()).callEvent()) return; // Paper
        """);
        source.replace("PathfinderGoalHorseTrap/e()/type_cast",
        //? if >= 1.15.2 {
            """
                ((WorldServer) this.a.world).strikeLightning(new EntityLightning(this.a.world, this.a.locX(), this.a.locY(), this.a.locZ(), true), org.bukkit.event.weather.LightningStrikeEvent.Cause.TRAP); // CraftBukkit
        """);
        //?} else {
        /*    """
                ((WorldServer) this.a.world).strikeLightning(new EntityLightning(this.a.world, this.a.locX, this.a.locY, this.a.locZ, true), org.bukkit.event.weather.LightningStrikeEvent.Cause.TRAP); // CraftBukkit
        """);
        *///?}
        source.replace("PathfinderGoalHorseTrap/e()/use entityskeleton", """
                if (entityskeleton != null) entityskeleton.startRiding(this.a); // CraftBukkit
        """);
        source.insert("before PathfinderGoalHorseTrap/e()/entityskeleton1", """
                    if (entityhorseabstract == null) continue; // CraftBukkit
        """);
        source.replace(
            //? if >= 1.15.2 {
            "before PathfinderGoalHorseTrap/e()/use entityskeleton1", "before PathfinderGoalHorseTrap/e()/call h",
            //?} else {
            /*"before PathfinderGoalHorseTrap/e()/use entityskeleton1", "before PathfinderGoalHorseTrap/e()/call f",
            *///?}
            """
                    if (entityskeleton1 != null) entityskeleton1.startRiding(entityhorseabstract); // CraftBukkit
        """);
        source.replace("after PathfinderGoalHorseTrap/a(DifficultyDamageScaler)/call setAgeRaw", "before PathfinderGoalHorseTrap/a(DifficultyDamageScaler)/return", """
                if (!entityhorseskeleton.world.addEntity(entityhorseskeleton, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.TRAP)) return null; // CraftBukkit
        """);
        source.replace("before PathfinderGoalHorseTrap/a(DifficultyDamageScaler, EntityHorseAbstract)/call addEntity", "before PathfinderGoalHorseTrap/a(DifficultyDamageScaler, EntityHorseAbstract)/return", """
                if (!entityskeleton.world.addEntity(entityskeleton, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.JOCKEY)) return null; // CraftBukkit
        """);
    }
}
