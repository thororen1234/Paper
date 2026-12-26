package io.papermc.paper.transforms.net.minecraft.world.item.enchantment.effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnParticlesEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SpawnParticlesEffect/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/use serverLevel", """
                // Paper start - Hide soul speed particles for vanished players
                serverLevel.sendParticlesSource(
                    entity,
        """);
        source.insert("after SpawnParticlesEffect/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/access particle", """
                    false,
                    false,
                    // Paper end - Hide soul speed particles for vanished players
        """);
    }
}
