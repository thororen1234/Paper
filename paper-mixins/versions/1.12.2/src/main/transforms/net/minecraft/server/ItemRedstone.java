package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemRedstone implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemRedstone/a(EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/null_literal", """
                if (!itemstack.isEmpty() && entityhuman.a(blockposition1, enumdirection, itemstack) && world.a(world.getType(blockposition1).getBlock(), blockposition1, false, enumdirection, (Entity) null) && Blocks.REDSTONE_WIRE.canPlace(world, blockposition1)) { // CraftBukkit
        """);
    }
}
