package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InfestedMobEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("InfestedMobEffect/spawnSilverfish(ServerLevel, LivingEntity, double, double, double)/call addFreshEntity", """
                    // CraftBukkit start
                    if (!level.addFreshEntity(silverfish, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.POTION_EFFECT)) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
