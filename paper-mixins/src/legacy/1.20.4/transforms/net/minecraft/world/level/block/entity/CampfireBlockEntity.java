package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CampfireBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CampfireBlockEntity/quickCheck", """
            public final boolean[] stopCooking; // Paper - Add more Campfire API
        """);
        source.insert("tail CampfireBlockEntity/<init>(BlockPos, BlockState)", """
                this.stopCooking = new boolean[4]; // Paper - Add more Campfire API
        """);
        source.insert("before CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/j", """
                        if (!campfire.stopCooking[i]) { // Paper - Add more Campfire API
        """);
        source.insert("after CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/j", """
                        } // Paper - Add more Campfire API
        """);
        //? if >= 1.21.1 {
        source.replace("before CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/call map", "before CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/call value", """
                            // Paper start - add recipe to cook events
                            Optional<RecipeHolder<CampfireCookingRecipe>> recipeHolderOptional = campfire.quickCheck.getRecipeFor(singlerecipeinput, world);
                            ItemStack itemstack1 = recipeHolderOptional.map((recipeholder) -> {
                                // Paper end - Add recipe to cook events
        """);
        //?} else {
        /*source.replace("after CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/new_array", "before CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/call value", """
                            // Paper start - Add recipe to cook events; re-use recipeHolderOptional below
                            Optional<RecipeHolder<CampfireCookingRecipe>> recipeHolderOptional = campfire.quickCheck.getRecipeFor(inventorysubcontainer, world);
                            ItemStack itemstack1 = (ItemStack) recipeHolderOptional.map((recipeholder) -> {
                                // Paper end - Add recipe to cook events
        """);
        *///?}
        source.replace("CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/call at", """
                                BlockCookEvent blockCookEvent = new BlockCookEvent(CraftBlock.at(world, pos), source, result, (org.bukkit.inventory.CookingRecipe<?>) recipeHolderOptional.map(RecipeHolder::toBukkitRecipe).orElse(null)); // Paper - Add recipe to cook events
        """);
        source.replace("CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/call getX", """
                                // Paper start - Fix item locations dropped from campfires
                                double deviation = 0.05F * RandomSource.GAUSSIAN_SPREAD_FACTOR;
                                while (!itemstack1.isEmpty()) {
                                    net.minecraft.world.entity.item.ItemEntity droppedItem = new net.minecraft.world.entity.item.ItemEntity(world, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, itemstack1.split(world.random.nextInt(21) + 10));
                                    droppedItem.setDeltaMovement(world.random.triangle(0.0D, deviation), world.random.triangle(0.2D, deviation), world.random.triangle(0.0D, deviation));
                                    world.addFreshEntity(droppedItem);
                                }
                                // Paper end - Fix item locations dropped from campfires
        """);
        source.insert(
            //? if >= 1.20.6 {
            "tail CampfireBlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)",
            //?} else {
            /*"tail CampfireBlockEntity/load(CompoundTag)",
            *///?}
            """
                // Paper start - Add more Campfire API
                if (nbt.contains("Paper.StopCooking", org.bukkit.craftbukkit.util.CraftMagicNumbers.NBT.TAG_BYTE_ARRAY)) {
                    byte[] abyte = nbt.getByteArray("Paper.StopCooking");
                    boolean[] cookingState = new boolean[4];
                    for (int index = 0; index < abyte.length; index++) {
                        cookingState[index] = abyte[index] == 1;
                    }
                    System.arraycopy(cookingState, 0, this.stopCooking, 0, Math.min(this.stopCooking.length, abyte.length));
                }
                // Paper end - Add more Campfire API
        """);
        source.insert(
            //? if >= 1.20.6 {
            "tail CampfireBlockEntity/saveAdditional(CompoundTag, HolderLookup.Provider)",
            //?} else {
            /*"tail CampfireBlockEntity/saveAdditional(CompoundTag)",
            *///?}
            """
                // Paper start - Add more Campfire API
                byte[] cookingState = new byte[4];
                for (int index = 0; index < cookingState.length; index++) {
                    cookingState[index] = (byte) (this.stopCooking[index] ? 1 : 0);
                }
                nbt.putByteArray("Paper.StopCooking", cookingState);
                // Paper end - Add more Campfire API
        """);
    }
}
