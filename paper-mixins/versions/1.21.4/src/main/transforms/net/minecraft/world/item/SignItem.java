package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SignItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head SignItem", """
            public static BlockPos openSign; // CraftBukkit
        """);
        source.replace("SignItem/updateCustomBlockEntityTag(BlockPos, Level, Player, ItemStack, BlockState)/use signBlock", """
                    // CraftBukkit start - SPIGOT-4678
                    // signBlock.openTextEdit(player, signBlockEntity, true);
                    SignItem.openSign = pos;
                    // CraftBukkit end
        """);
    }
}
