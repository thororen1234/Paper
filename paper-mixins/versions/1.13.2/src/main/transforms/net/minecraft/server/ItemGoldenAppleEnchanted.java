package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemGoldenAppleEnchanted implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ItemGoldenAppleEnchanted/a(ItemStack, World, EntityHuman)/parenthesized", "after ItemGoldenAppleEnchanted/a(ItemStack, World, EntityHuman)/access ABSORBTION", """
                    // CraftBukkit start
                    entityhuman.addEffect(new MobEffect(MobEffects.REGENERATION, 400, 1), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD);
                    entityhuman.addEffect(new MobEffect(MobEffects.RESISTANCE, 6000, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD);
                    entityhuman.addEffect(new MobEffect(MobEffects.FIRE_RESISTANCE, 6000, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD);
                    entityhuman.addEffect(new MobEffect(MobEffects.ABSORBTION, 2400, 3), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD);
                    // CraftBukkit end
        """);
    }
}
