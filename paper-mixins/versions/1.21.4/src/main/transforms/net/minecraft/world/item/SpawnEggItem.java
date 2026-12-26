package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnEggItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SpawnEggItem/useOn(UseOnContext)/spawner", """
                        if (level.paperConfig().entities.spawning.disableMobSpawnerSpawnEggTransformation) return InteractionResult.FAIL; // Paper - Allow disabling mob spawner spawn egg transformation
        """);
        source.replace("SpawnEggItem/spawnOffspringFromSpawnEgg(Player, Mob, EntityType<? extends Mob>, ServerLevel, Vec3, ItemStack)/call addFreshEntityWithPassengers", """
                            serverLevel.addFreshEntityWithPassengers(breedOffspring, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER_EGG); // CraftBukkit
        """);
    }
}
