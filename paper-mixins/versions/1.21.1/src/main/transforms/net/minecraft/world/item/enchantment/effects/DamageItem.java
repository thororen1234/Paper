package io.papermc.paper.transforms.net.minecraft.world.item.enchantment.effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DamageItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DamageItem/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/pos", "tail DamageItem/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)", """
                // ServerPlayer serverPlayer2 = context.owner() instanceof ServerPlayer serverPlayer ? serverPlayer : null; // Paper - always pass in entity
                context.itemStack().hurtAndBreak((int)this.amount.calculate(level), world, context.owner(), context.onBreak()); // Paper - always pass in entity
        """);
    }
}
