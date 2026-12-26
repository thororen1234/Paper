package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ingredient implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head Ingredient/display()", """
                // Paper start - show exact ingredients in recipe book
                if (this.isExact()) {
                    return new SlotDisplay.Composite(this.itemStacks().stream().<SlotDisplay>map(SlotDisplay.ItemStackSlotDisplay::new).toList());
                }
                // Paper end - show exact ingredients in recipe book
        """);
    }
}
