package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrewingStandMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/int_literal [3/12]", "before BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/new BrewingStandMenu.IngredientsSlot", """
                // Paper start - custom potion mixes
                this.addSlot(new BrewingStandMenu.PotionSlot(inventory, 0, 56, 51, potionbrewer));
                this.addSlot(new BrewingStandMenu.PotionSlot(inventory, 1, 79, 58, potionbrewer));
                this.addSlot(new BrewingStandMenu.PotionSlot(inventory, 2, 102, 51, potionbrewer));
                // Paper end - custom potion mixes
        """);
        source.replace("BrewingStandMenu/quickMoveStack(Player, int)/access PotionSlot", """
                        } else if (BrewingStandMenu.PotionSlot.mayPlaceItem(itemstack, this.player.player.level().potionBrewing())) { // Paper - custom potion mixes
        """);
        source.replace("before BrewingStandMenu/PotionSlot/<init>(Container, int, int, int)", "head BrewingStandMenu/PotionSlot/<init>(Container, int, int, int)", """
                private final PotionBrewing potionBrewing; // Paper - custom potion mixes
                public PotionSlot(Container inventory, int index, int x, int y, PotionBrewing potionBrewing) { // Paper - custom potion mixes
        """);
        source.insert("tail BrewingStandMenu/PotionSlot/<init>(Container, int, int, int)", """
                    this.potionBrewing = potionBrewing; // Paper - custom potion mixes
        """);
        source.replace("head BrewingStandMenu/PotionSlot/mayPlace(ItemStack)/block", "tail BrewingStandMenu/PotionSlot/mayPlace(ItemStack)", """
                    return PotionSlot.mayPlaceItem(stack, this.potionBrewing); // Paper - custom potion mixes
        """);
        source.replace("before BrewingStandMenu/PotionSlot/mayPlaceItem(ItemStack)", "tail BrewingStandMenu/PotionSlot/mayPlaceItem(ItemStack)", """
                public static boolean mayPlaceItem(ItemStack stack, PotionBrewing potionBrewing) { // Paper - custom potion mixes
                    return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION) || stack.is(Items.GLASS_BOTTLE) || potionBrewing.isCustomInput(stack); // Paper - Custom Potion Mixes
        """);
    }
}
