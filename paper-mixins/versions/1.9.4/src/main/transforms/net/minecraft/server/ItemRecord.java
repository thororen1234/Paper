package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemRecord implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ItemRecord/a(ItemStack, EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/access isClientSide", """
                        if (true) return EnumInteractionResult.SUCCESS; // CraftBukkit - handled in ItemStack
        """);
    }
}
