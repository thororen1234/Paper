package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemMilkBucket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemMilkBucket/a(ItemStack, World, EntityLiving)/call removeAllEffects", """
                    entityliving.removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.MILK); // CraftBukkit
        """);
    }
}
