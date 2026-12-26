package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShulkerBoxDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ShulkerBoxDispenseBehavior/execute(BlockSource, ItemStack)/craftItem", """
                    CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
    }
}
