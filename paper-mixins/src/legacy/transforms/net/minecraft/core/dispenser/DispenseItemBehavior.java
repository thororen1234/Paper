package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/entityfireworks", """
                        FireworkRocketEntity entityfireworks = new FireworkRocketEntity(pointer.getLevel(), itemstack1, pointer.x(), pointer.y(), pointer.x(), true); // Paper - GH-2871 - fix last firework in stack having no effects when dispensed
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [56/132]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [40/91]", """
                                stack = new ItemStack(item); // Paper - clear tag
        """);
    }
}
