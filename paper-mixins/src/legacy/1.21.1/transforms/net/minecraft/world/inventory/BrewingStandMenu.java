package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrewingStandMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BrewingStandMenu/<init>(int, Inventory)", "tail BrewingStandMenu/<init>(int, Inventory)", """
                this(syncId, playerInventory, new SimpleContainer(5), new io.papermc.paper.inventory.BrewingSimpleContainerData()); // Paper - Add totalBrewTime
        """);
        source.replace(
            //? if >= 1.21.3 {
            "BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/use checkContainerDataCount",
            //?} else {
            /*"after BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/call checkContainerSize", "after BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/call checkContainerDataCount",
            *///?}
            """
                checkContainerDataCount(propertyDelegate, 3); // Paper - Add recipeBrewTime
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/use this [4/10]", "before BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/use potionbrewer",
            //?} else {
            /*"before BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/int_literal [3/12]", "before BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/new BrewingStandMenu.IngredientsSlot",
            *///?}
            """
                // Paper start - custom potion mixes
                this.addSlot(new BrewingStandMenu.PotionSlot(inventory, 0, 56, 51, potionbrewer));
                this.addSlot(new BrewingStandMenu.PotionSlot(inventory, 1, 79, 58, potionbrewer));
                this.addSlot(new BrewingStandMenu.PotionSlot(inventory, 2, 102, 51, potionbrewer));
                // Paper end - custom potion mixes
        """);
        source.replace("BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/call addDataSlots", """
                // Paper start - Add recipeBrewTime
                this.addDataSlots(new SimpleContainerData(2) {
                    @Override
                    public int get(final int index) {
                        if (index == 0) return 400 * propertyDelegate.get(index) / propertyDelegate.get(2);
                        return propertyDelegate.get(index);
                    }

                    @Override
                    public void set(final int index, final int value) {
                        propertyDelegate.set(index, value);
                    }
                });
                // Paper end - Add recipeBrewTime
        """);
        source.replace("BrewingStandMenu/quickMoveStack(Player, int)/access PotionSlot", """
                        } else if (BrewingStandMenu.PotionSlot.mayPlaceItem(itemstack, this.player.player.level().potionBrewing())) { // Paper - custom potion mixes
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before BrewingStandMenu/PotionSlot/<init>(Container, int, int, int)", "after BrewingStandMenu/PotionSlot/<init>(Container, int, int, int)/x",
            //?} else {
            /*"before BrewingStandMenu/PotionSlot/<init>(Container, int, int, int)", "head BrewingStandMenu/PotionSlot/<init>(Container, int, int, int)",
            *///?}
            """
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
