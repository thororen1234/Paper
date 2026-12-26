package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemRecord implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.13.2 {
            "after ItemRecord/a(ItemActionContext)/access isClientSide",
            //?} else if >= 1.11.2 {
            /*"before ItemRecord/a(EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/itemstack",
            *///?} else {
            /*"after ItemRecord/a(ItemStack, EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/access isClientSide",
            *///?}
            """
                        if (true) return EnumInteractionResult.SUCCESS; // CraftBukkit - handled in ItemStack
        """);
    }
}
