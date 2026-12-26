package io.papermc.paper.transforms.net.minecraft.world.item.enchantment.effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SummonEntityEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SummonEntityEffect/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/call addFreshEntityWithPassengers", """
                                world.addFreshEntityWithPassengers(entity1, CreatureSpawnEvent.SpawnReason.ENCHANTMENT); // Paper - Fix typo when adding summoned entity
        """);
    }
}
