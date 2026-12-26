package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemGoldenApple implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ItemGoldenApple/a(ItemStack, World, EntityHuman)/parenthesized", "after ItemGoldenApple/a(ItemStack, World, EntityHuman)/access ABSORBTION", """
                    // CraftBukkit start
                    entityhuman.addEffect(new MobEffect(MobEffects.REGENERATION, 100, 1), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD);
                    entityhuman.addEffect(new MobEffect(MobEffects.ABSORBTION, 2400, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD);
                    // CraftBukkit end
        """);
    }
}
