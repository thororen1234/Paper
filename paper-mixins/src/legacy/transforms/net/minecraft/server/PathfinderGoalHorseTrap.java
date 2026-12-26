package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalHorseTrap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PathfinderGoalHorseTrap/e()/use entityskeleton", """
                if (entityskeleton != null) entityskeleton.startRiding(this.a); // CraftBukkit
        """);
        source.insert("after PathfinderGoalHorseTrap/e()/entityhorse", """
                    if (entityhorse == null) continue; // CraftBukkit
        """);
        source.replace("before PathfinderGoalHorseTrap/e()/use entityskeleton1", "before PathfinderGoalHorseTrap/e()/call g", """
                    if (entityskeleton1 != null) entityskeleton1.startRiding(entityhorse); // CraftBukkit
        """);
        source.replace("after PathfinderGoalHorseTrap/a(DifficultyDamageScaler)/call setAgeRaw", "before PathfinderGoalHorseTrap/a(DifficultyDamageScaler)/return", """
                if (!entityhorse.world.addEntity(entityhorse, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.TRAP)) return null; // CraftBukkit
        """);
        source.replace("before PathfinderGoalHorseTrap/a(DifficultyDamageScaler, EntityHorse)/call addEntity", "before PathfinderGoalHorseTrap/a(DifficultyDamageScaler, EntityHorse)/return", """
                if (!entityskeleton.world.addEntity(entityskeleton, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.JOCKEY)) return null; // CraftBukkit
        """);
    }
}
