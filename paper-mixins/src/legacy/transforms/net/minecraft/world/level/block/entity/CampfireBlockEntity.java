package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CampfireBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.19.4 {
            "after CampfireBlockEntity/quickCheck",
            //?} else {
            /*"after CampfireBlockEntity/cookingTime",
            *///?}
            """
            public final boolean[] stopCooking; // Paper
        """);
        source.insert("tail CampfireBlockEntity/<init>(BlockPos, BlockState)", """
                this.stopCooking = new boolean[4]; // Paper
        """);
        source.insert("before CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/j", """
                        if (!campfire.stopCooking[i]) { // Paper
        """);
        source.insert("after CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/j", """
                        } // Paper
        """);
        source.replace("after CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/new_array", "after CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/recipecampfire",
        //? if >= 1.19.4 {
            """
                            Optional<CampfireCookingRecipe> recipe = campfire.quickCheck.getRecipeFor( inventorysubcontainer, world);
                            ItemStack itemstack1 = (ItemStack) recipe.map((recipecampfire) -> {
                                // Paper end
        """);
        //?} else {
        /*    """
                            // Paper start
                            Optional<CampfireCookingRecipe> recipe = world.getRecipeManager().getRecipeFor(RecipeType.CAMPFIRE_COOKING, inventorysubcontainer, world);
                            ItemStack itemstack1 = (ItemStack) recipe.map((recipecampfire) -> {
                                // Paper end
        """);
        *///?}
        source.replace("CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/call at", """
                            BlockCookEvent blockCookEvent = new BlockCookEvent(CraftBlock.at(world, pos), source, result, (org.bukkit.inventory.CookingRecipe<?>) recipe.map(CampfireCookingRecipe::toBukkitRecipe).orElse(null)); // Paper
        """);
        source.replace("CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/call getX", """
                            // Paper start
                            net.minecraft.world.entity.item.ItemEntity droppedItem = new net.minecraft.world.entity.item.ItemEntity(world, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, itemstack1.split(world.random.nextInt(21) + 10));
                            droppedItem.setDeltaMovement(world.random.nextGaussian() * 0.05D, world.random.nextGaussian() * 0.05D + 0.2D, world.random.nextGaussian() * 0.05D);
                            world.addFreshEntity(droppedItem);
                            // Paper end
        """);
        source.insert("tail CampfireBlockEntity/load(CompoundTag)", """
                // Paper start
                if (nbt.contains("Paper.StopCooking", org.bukkit.craftbukkit.util.CraftMagicNumbers.NBT.TAG_BYTE_ARRAY)) {
                    byte[] abyte = nbt.getByteArray("Paper.StopCooking");
                    boolean[] cookingState = new boolean[4];
                    for (int index = 0; index < abyte.length; index++) {
                        cookingState[index] = abyte[index] == 1;
                    }
                    System.arraycopy(cookingState, 0, this.stopCooking, 0, Math.min(this.stopCooking.length, abyte.length));
                }
                // Paper end
        """);
        source.insert("tail CampfireBlockEntity/saveAdditional(CompoundTag)", """
                // Paper start
                byte[] cookingState = new byte[4];
                for (int index = 0; index < cookingState.length; index++) {
                    cookingState[index] = (byte) (this.stopCooking[index] ? 1 : 0);
                }
                nbt.putByteArray("Paper.StopCooking", cookingState);
                // Paper end
        """);
    }
}
