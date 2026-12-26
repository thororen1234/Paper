package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ItemFish/a(ItemStack, World, EntityHuman)/equal_to", "after ItemFish/a(ItemStack, World, EntityHuman)/access CONFUSION", """
                    // CraftBukkit start
                    entityhuman.addEffect(new MobEffect(MobEffects.POISON, 1200, 3), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD);
                    entityhuman.addEffect(new MobEffect(MobEffects.HUNGER, 300, 2), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD);
                    entityhuman.addEffect(new MobEffect(MobEffects.CONFUSION, 300, 1), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD);
                    // CraftBukkit end
        """);
    }
}
