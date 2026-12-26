package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CampfireBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/new_array", "after CampfireBlockEntity/cookTick(Level, BlockPos, BlockState, CampfireBlockEntity)/recipecampfire", """
                            // Paper start
                            Optional<CampfireCookingRecipe> recipe = world.getRecipeManager().getRecipeFor(RecipeType.CAMPFIRE_COOKING, inventorysubcontainer, world);
                            ItemStack itemstack1 = (ItemStack) recipe.map((recipecampfire) -> {
                                // Paper end
        """);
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
    }
}
