package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnEggItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SpawnEggItem/useOn(UseOnContext)/player", """
                            if (level.paperConfig().entities.spawning.disableMobSpawnerSpawnEggTransformation) return InteractionResult.FAIL; // Paper - Allow disabling mob spawner spawn egg transformation
        """);
        source.replace("SpawnEggItem/spawnOffspringFromSpawnEgg(Player, Mob, EntityType<? extends Mob>, ServerLevel, Vec3, ItemStack)/call addFreshEntityWithPassengers", """
                level.addFreshEntityWithPassengers(offspring, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER_EGG); // CraftBukkit
        """);
    }
}
