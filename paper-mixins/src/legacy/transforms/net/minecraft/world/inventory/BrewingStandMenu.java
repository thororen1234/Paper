package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrewingStandMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BrewingStandMenu/PotionSlot/mayPlaceItem(ItemStack)", "tail BrewingStandMenu/PotionSlot/mayPlaceItem(ItemStack)",
        //? if >= 1.20.4 {
            """
                    return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION) || stack.is(Items.GLASS_BOTTLE) || PotionBrewing.isCustomInput(stack); // Paper - Custom Potion Mixes
        """);
        //?} else {
        /*    """
                    return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION) || stack.is(Items.GLASS_BOTTLE) || PotionBrewing.isCustomInput(stack); // Paper
        """);
        *///?}
    }
}
