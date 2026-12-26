package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AgeableWaterCreature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AgeableWaterCreature/handleAirSupply(int)/call hurt", """
                        this.hurt(this.damageSources().drown().knownCause(org.bukkit.event.entity.EntityDamageEvent.DamageCause.DRYOUT), 2.0F); // Paper
        """);
        source.insert("before AgeableWaterCreature/checkSurfaceAgeableWaterCreatureSpawnRules(EntityType<? extends AgeableWaterCreature>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/conditional_and", """
                // Paper start - Make water animal spawn height configurable
                seaLevel = level.getMinecraftWorld().paperConfig().entities.spawning.wateranimalSpawnHeight.maximum.or(seaLevel);
                minSpawnLevel = level.getMinecraftWorld().paperConfig().entities.spawning.wateranimalSpawnHeight.minimum.or(minSpawnLevel);
                // Paper end - Make water animal spawn height configurable
        """);
    }
}
