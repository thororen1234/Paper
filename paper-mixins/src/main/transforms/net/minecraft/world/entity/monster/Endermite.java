package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Endermite implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Endermite/aiStep()/call discard", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("Endermite/checkEndermiteSpawnRules(EntityType<Endermite>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/call getX", """
                Player nearestPlayer = level.getNearestPlayerThatAffectsSpawning(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 5.0, true); // Paper - Affects Spawning API
        """);
    }
}
