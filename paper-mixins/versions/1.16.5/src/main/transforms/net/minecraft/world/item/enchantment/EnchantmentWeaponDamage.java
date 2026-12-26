package io.papermc.paper.transforms.net.minecraft.world.item.enchantment;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnchantmentWeaponDamage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EnchantmentWeaponDamage/a(EntityLiving, Entity, int)/new MobEffect", """
                        entityliving1.addEffect(new MobEffect(MobEffects.SLOWER_MOVEMENT, j, 3), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
    }
}
