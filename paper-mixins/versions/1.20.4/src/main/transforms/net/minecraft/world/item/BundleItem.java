package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BundleItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BundleItem/overrideStackedOnOther(ItemStack, Slot, ClickAction, Player)/i", "after BundleItem/overrideStackedOnOther(ItemStack, Slot, ClickAction, Player)/j", """
                        int j = add(stack, slot.safeTake(itemStack.getCount(), Math.max(0, i), player)); // Paper - prevent item addition on overfilled bundles - safeTake will yield EMPTY for amount == 0.
        """);
        source.replace("after BundleItem/add(ItemStack, ItemStack)/k", "after BundleItem/add(ItemStack, ItemStack)/equal_to", """
                    if (k <= 0) { // Paper - prevent item addition on overfilled bundles
        """);
    }
}
