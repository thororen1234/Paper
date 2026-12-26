package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemPotion/a(ItemStack, World, EntityLiving)/new MobEffect", """
                            entityliving.addEffect(new MobEffect(mobeffect), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.POTION_DRINK); // CraftBukkit
        """);
    }
}
