package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCake implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BlockCake/b(World, BlockPosition, IBlockData, EntityHuman)/call b", "before BlockCake/b(World, BlockPosition, IBlockData, EntityHuman)/i", """
                    // CraftBukkit start
                    // entityhuman.getFoodData().eat(2, 0.1F);
                    int oldFoodLevel = entityhuman.getFoodData().foodLevel;

                    org.bukkit.event.entity.FoodLevelChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callFoodLevelChangeEvent(entityhuman, 2 + oldFoodLevel);

                    if (!event.isCancelled()) {
                        entityhuman.getFoodData().eat(event.getFoodLevel() - oldFoodLevel, 0.1F);
                    }

                    ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutUpdateHealth(((EntityPlayer) entityhuman).getBukkitEntity().getScaledHealth(), entityhuman.getFoodData().foodLevel, entityhuman.getFoodData().saturationLevel));
                    // CraftBukkit end
        """);
    }
}
