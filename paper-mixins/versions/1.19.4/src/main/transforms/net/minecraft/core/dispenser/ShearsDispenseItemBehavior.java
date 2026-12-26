package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShearsDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ShearsDispenseItemBehavior/execute(BlockSource, ItemStack)/call getX", "after ShearsDispenseItemBehavior/execute(BlockSource, ItemStack)/craftItem", """
                CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack); // Paper - ignore stack size on damageable items
        """);
    }
}
