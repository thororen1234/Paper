package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCake implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockCake/a(GeneratorAccess, BlockPosition, IBlockData, EntityHuman)/call eat", "before BlockCake/a(GeneratorAccess, BlockPosition, IBlockData, EntityHuman)/i", """
                    // CraftBukkit start
                    // entityhuman.getFoodData().eat(2, 0.1F);
                    int oldFoodLevel = entityhuman.getFoodData().foodLevel;

                    org.bukkit.event.entity.FoodLevelChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callFoodLevelChangeEvent(entityhuman, 2 + oldFoodLevel);

                    if (!event.isCancelled()) {
                        entityhuman.getFoodData().eat(event.getFoodLevel() - oldFoodLevel, 0.1F);
                    }

                    ((net.minecraft.server.level.EntityPlayer) entityhuman).getBukkitEntity().sendHealthUpdate();
                    // CraftBukkit end
        """);
    }
}
