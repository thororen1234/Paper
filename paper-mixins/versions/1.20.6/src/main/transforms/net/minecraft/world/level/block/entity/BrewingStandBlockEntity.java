package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrewingStandBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BrewingStandBlockEntity/canPlaceItem(int, ItemStack)/if", """
                PotionBrewing potionbrewer = this.level != null ? this.level.potionBrewing() : PotionBrewing.EMPTY; // Paper - move up
        """);
        source.replace("BrewingStandBlockEntity/canPlaceItem(int, ItemStack)/potionbrewer", "");
        source.replace("BrewingStandBlockEntity/canPlaceItem(int, ItemStack)/call is", """
                    return slot == 4 ? stack.is(Items.BLAZE_POWDER) : (stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION) || stack.is(Items.GLASS_BOTTLE) || potionbrewer.isCustomInput(stack)) && this.getItem(slot).isEmpty(); // Paper - Custom Potion Mixes
        """);
    }
}
