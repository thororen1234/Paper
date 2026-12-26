package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFood implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ItemFood/a(ItemStack, World, EntityHuman)/less_than", "after ItemFood/a(ItemStack, World, EntityHuman)/new MobEffect", """
                    entityhuman.addEffect(new MobEffect(this.k), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD); // CraftBukkit
        """);
    }
}
