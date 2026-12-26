package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ArmorItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ArmorItem/dispenseArmor(BlockSource, ItemStack)/itemstack1", """
                    ItemStack itemstack1 = armor.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("after ArmorItem/dispenseArmor(BlockSource, ItemStack)/call isCancelled", "before ArmorItem/dispenseArmor(BlockSource, ItemStack)/return [2/4]", """
                        // armor.grow(1); // Paper - shrink below
        """);
        source.insert("before ArmorItem/dispenseArmor(BlockSource, ItemStack)/call equals", """
                    boolean shrink = true; // Paper
        """);
        source.replace("after ArmorItem/dispenseArmor(BlockSource, ItemStack)/call equals", "after ArmorItem/dispenseArmor(BlockSource, ItemStack)/call grow [2/2]", """
                        shrink = false; // Paper - shrink below
        """);
        source.insert("before ArmorItem/dispenseArmor(BlockSource, ItemStack)/return [4/4]", """
                    if (shrink) armor.shrink(1); // Paper
        """);
    }
}
