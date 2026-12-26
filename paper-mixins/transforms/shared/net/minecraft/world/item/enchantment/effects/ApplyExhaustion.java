package io.papermc.paper.transforms.net.minecraft.world.item.enchantment.effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ApplyExhaustion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ApplyExhaustion/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/call calculate", """
                    livingEntity.causeFoodExhaustion(this.amount.calculate(enchantmentLevel), org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.ENCHANTMENT_EFFECT); // Paper - add ExhaustionReason
        """);
    }
}
