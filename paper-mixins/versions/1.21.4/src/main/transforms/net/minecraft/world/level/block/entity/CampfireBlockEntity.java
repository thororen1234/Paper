package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CampfireBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CampfireBlockEntity/cookingTime", """
            public final boolean[] stopCooking = new boolean[4]; // Paper - Add more Campfire API
        """);
        source.insert("after CampfireBlockEntity/cookTick(ServerLevel, BlockPos, BlockState, CampfireBlockEntity, RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe>)/assignment", """
                        if (!campfire.stopCooking[i]) { // Paper - Add more Campfire API
        """);
        source.insert("before CampfireBlockEntity/cookTick(ServerLevel, BlockPos, BlockState, CampfireBlockEntity, RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe>)/access cookingTime", """
                        } // Paper - Add more Campfire API
        """);
        source.replace("before CampfireBlockEntity/cookTick(ServerLevel, BlockPos, BlockState, CampfireBlockEntity, RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe>)/call map", "after CampfireBlockEntity/cookTick(ServerLevel, BlockPos, BlockState, CampfireBlockEntity, RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe>)/use check", """
                            // Paper start - add recipe to cook events
                            final var optionalCookingRecipe = check.getRecipeFor(singleRecipeInput, level);
                            ItemStack itemStack1 = optionalCookingRecipe
        """);
        source.insert("before CampfireBlockEntity/cookTick(ServerLevel, BlockPos, BlockState, CampfireBlockEntity, RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe>)/call isItemEnabled", """
                            // Paper end - add recipe to cook events
        """);
        source.replace("CampfireBlockEntity/cookTick(ServerLevel, BlockPos, BlockState, CampfireBlockEntity, RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe>)/call getX", """
                                // CraftBukkit start - fire BlockCookEvent
                                org.bukkit.craftbukkit.inventory.CraftItemStack source = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack);
                                org.bukkit.inventory.ItemStack result = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemStack1);

                                org.bukkit.event.block.BlockCookEvent blockCookEvent = new org.bukkit.event.block.BlockCookEvent(
                                    org.bukkit.craftbukkit.block.CraftBlock.at(level, pos),
                                    source,
                                    result,
                                    (org.bukkit.inventory.CookingRecipe<?>) optionalCookingRecipe.map(RecipeHolder::toBukkitRecipe).orElse(null) // Paper -Add recipe to cook events
                                );

                                if (!blockCookEvent.callEvent()) {
                                    return;
                                }

                                result = blockCookEvent.getResult();
                                itemStack1 = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(result);
                                // CraftBukkit end
                                // Paper start - Fix item locations dropped from campfires
                                double deviation = 0.05F * RandomSource.GAUSSIAN_SPREAD_FACTOR;
                                while (!itemStack1.isEmpty()) {
                                    net.minecraft.world.entity.item.ItemEntity droppedItem = new net.minecraft.world.entity.item.ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, itemStack1.split(level.random.nextInt(21) + 10));
                                    droppedItem.setDeltaMovement(level.random.triangle(0.0D, deviation), level.random.triangle(0.2D, deviation), level.random.triangle(0.0D, deviation));
                                    level.addFreshEntity(droppedItem);
                                }
                                // Paper end - Fix item locations dropped from campfires
        """);
        source.insert("tail CampfireBlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)", """

                // Paper start - Add more Campfire API
                if (tag.contains("Paper.StopCooking", org.bukkit.craftbukkit.util.CraftMagicNumbers.NBT.TAG_BYTE_ARRAY)) {
                    byte[] abyte = tag.getByteArray("Paper.StopCooking");
                    boolean[] cookingState = new boolean[4];
                    for (int index = 0; index < abyte.length; index++) {
                        cookingState[index] = abyte[index] == 1;
                    }
                    System.arraycopy(cookingState, 0, this.stopCooking, 0, Math.min(this.stopCooking.length, abyte.length));
                }
                // Paper end - Add more Campfire API
        """);
        source.insert("tail CampfireBlockEntity/saveAdditional(CompoundTag, HolderLookup.Provider)", """
                // Paper start - Add more Campfire API
                byte[] cookingState = new byte[4];
                for (int index = 0; index < cookingState.length; index++) {
                    cookingState[index] = (byte) (this.stopCooking[index] ? 1 : 0);
                }
                tag.putByteArray("Paper.StopCooking", cookingState);
                // Paper end - Add more Campfire API
        """);
        source.replace("CampfireBlockEntity/placeFood(ServerLevel, LivingEntity, ItemStack)/call value", """
                        // CraftBukkit start
                        org.bukkit.event.block.CampfireStartEvent event = new org.bukkit.event.block.CampfireStartEvent(
                            org.bukkit.craftbukkit.block.CraftBlock.at(this.level,this.worldPosition),
                            org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(stack),
                            (org.bukkit.inventory.CampfireRecipe) recipeFor.get().toBukkitRecipe()
                        );
                        this.level.getCraftServer().getPluginManager().callEvent(event);
                        this.cookingTime[i] = event.getTotalCookTime(); // i -> event.getTotalCookTime()
                        // CraftBukkit end
        """);
    }
}
