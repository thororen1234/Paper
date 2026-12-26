package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrewingStandBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before BrewingStandBlockEntity/lastPotionCount",
            //?} else {
            /*"after BrewingStandBlockEntity/brewTime",
            *///?}
            """
            public int recipeBrewTime = 400; // Paper - Add recipeBrewTime
        """);
        source.replace("BrewingStandBlockEntity/lastTick", """
            // private int lastTick = MinecraftServer.currentTick; // Paper - remove anti tick skipping measures / wall time
        """);
        source.insert("before BrewingStandBlockEntity/<init>(BlockPos, BlockState)/anonymous/get(int)/default_case_label", """
                            // Paper start - Add recipeBrewTime
                            case 2:
                                j = BrewingStandBlockEntity.this.recipeBrewTime;
                                break;
                            // Paper end - Add recipeBrewTime
        """);
        source.insert("after BrewingStandBlockEntity/<init>(BlockPos, BlockState)/anonymous/set(int, int)/access fuel", """
                                // Paper start - Add recipeBrewTime
                            case 2:
                                BrewingStandBlockEntity.this.recipeBrewTime = value;
                                break;
                            // Paper end - Add recipeBrewTime
        """);
        source.replace("head BrewingStandBlockEntity/<init>(BlockPos, BlockState)/anonymous/getCount()/block", "tail BrewingStandBlockEntity/<init>(BlockPos, BlockState)/anonymous/getCount()", """
                        return 3; // Paper - Add recipeBrewTime
        """);
        source.replace("after BrewingStandBlockEntity/serverTick(Level, BlockPos, BlockState, BrewingStandBlockEntity)/itemstack1", "after BrewingStandBlockEntity/serverTick(Level, BlockPos, BlockState, BrewingStandBlockEntity)/assignment [2/7]", """

                // Paper - remove anti tick skipping measures / wall time
        """);
        source.replace(
            //? if >= 1.21.3 {
            "BrewingStandBlockEntity/serverTick(Level, BlockPos, BlockState, BrewingStandBlockEntity)/minus_assignment",
            //?} else {
            /*"before BrewingStandBlockEntity/serverTick(Level, BlockPos, BlockState, BrewingStandBlockEntity)/minus_assignment", "before BrewingStandBlockEntity/serverTick(Level, BlockPos, BlockState, BrewingStandBlockEntity)/flag2",
            *///?}
            """
                    --blockEntity.brewTime; // Paper - remove anti tick skipping measures / wall time - revert to vanilla
        """);
        source.replace("BrewingStandBlockEntity/serverTick(Level, BlockPos, BlockState, BrewingStandBlockEntity)/call getTotalBrewTime", """
                    blockEntity.recipeBrewTime = event.getRecipeBrewTime(); // Paper - use recipe brew time from event
                    blockEntity.brewTime = event.getBrewingTime(); // 400 -> event.getTotalBrewTime() // Paper - use brewing time from event
        """);
        source.insert("before BrewingStandBlockEntity/canPlaceItem(int, ItemStack)/if", """
                PotionBrewing potionbrewer = this.level != null ? this.level.potionBrewing() : PotionBrewing.EMPTY; // Paper - move up
        """);
        //? if >= 1.21.3 {
        source.replace("BrewingStandBlockEntity/canPlaceItem(int, ItemStack)/access EMPTY", "");
        //?} else {
        /*source.replace("BrewingStandBlockEntity/canPlaceItem(int, ItemStack)/potionbrewer", "");
        *///?}
        source.replace("BrewingStandBlockEntity/canPlaceItem(int, ItemStack)/call is",
        //? if >= 1.21.3 {
            """
                    return slot == 4 ? stack.is(ItemTags.BREWING_FUEL) : (stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION) || stack.is(Items.GLASS_BOTTLE) || potionbrewer.isCustomInput(stack)) && this.getItem(slot).isEmpty(); // Paper - Custom Potion Mixes
        """);
        //?} else {
        /*    """
                    return slot == 4 ? stack.is(Items.BLAZE_POWDER) : (stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION) || stack.is(Items.GLASS_BOTTLE) || potionbrewer.isCustomInput(stack)) && this.getItem(slot).isEmpty(); // Paper - Custom Potion Mixes
        """);
        *///?}
    }
}
