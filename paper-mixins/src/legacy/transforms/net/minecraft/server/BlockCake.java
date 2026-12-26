package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCake implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.14.4 {
            "before BlockCake/a(GeneratorAccess, BlockPosition, IBlockData, EntityHuman)/call eat", "before BlockCake/a(GeneratorAccess, BlockPosition, IBlockData, EntityHuman)/i",
            //?} else if >= 1.13.2 {
            /*"after BlockCake/a(GeneratorAccess, BlockPosition, IBlockData, EntityHuman)/call a", "before BlockCake/a(GeneratorAccess, BlockPosition, IBlockData, EntityHuman)/i",
            *///?} else {
            /*"after BlockCake/b(World, BlockPosition, IBlockData, EntityHuman)/call b", "before BlockCake/b(World, BlockPosition, IBlockData, EntityHuman)/i",
            *///?}
            """
                    // CraftBukkit start
                    // entityhuman.getFoodData().eat(2, 0.1F);
                    int oldFoodLevel = entityhuman.getFoodData().foodLevel;

                    org.bukkit.event.entity.FoodLevelChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callFoodLevelChangeEvent(entityhuman, 2 + oldFoodLevel);

                    if (!event.isCancelled()) {
                        entityhuman.getFoodData().eat(event.getFoodLevel() - oldFoodLevel, 0.1F);
                    }

                    ((EntityPlayer) entityhuman).getBukkitEntity().sendHealthUpdate();
                    // CraftBukkit end
        """);
    }
}
