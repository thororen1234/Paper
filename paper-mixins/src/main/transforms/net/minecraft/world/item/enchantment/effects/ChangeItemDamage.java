package io.papermc.paper.transforms.net.minecraft.world.item.enchantment.effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChangeItemDamage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChangeItemDamage/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/call owner", """
                    //ServerPlayer player = item.owner() instanceof ServerPlayer sp ? sp : null; // Paper - EntityDamageItemEvent - always pass in entity
        """);
        source.replace("ChangeItemDamage/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/call onBreak", """
                    itemStack.hurtAndBreak(change, serverLevel, item.owner(), item.onBreak()); // Paper - EntityDamageItemEvent - always pass in entity
        """);
    }
}
