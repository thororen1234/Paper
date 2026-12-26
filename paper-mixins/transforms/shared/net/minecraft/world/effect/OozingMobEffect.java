package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OozingMobEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("OozingMobEffect/spawnSlimeOffspring(Level, double, double, double)/call addFreshEntity", """
                    level.addFreshEntity(slime, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.POTION_EFFECT); // CraftBukkit
        """);
    }
}
