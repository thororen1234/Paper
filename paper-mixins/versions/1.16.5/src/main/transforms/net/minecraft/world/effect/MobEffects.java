package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobEffects implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MobEffects/a(int, String, MobEffectList)", """
            // CraftBukkit start
            static {
                for (Object effect : IRegistry.MOB_EFFECT) {
                    org.bukkit.potion.PotionEffectType.registerPotionEffectType(new org.bukkit.craftbukkit.potion.CraftPotionEffectType((MobEffectList) effect));
                }
            }
            // CraftBukkit end

        """);
    }
}
