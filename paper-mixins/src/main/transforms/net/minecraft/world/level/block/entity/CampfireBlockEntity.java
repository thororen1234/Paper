package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CampfireBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CampfireBlockEntity/cookingTime", "    public final boolean[] stopCooking = new boolean[4]; // Paper - Add more Campfire API\n");
        source.insert("after CampfireBlockEntity/cookTick(ServerLevel, BlockPos, BlockState, CampfireBlockEntity, RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe>)/assignment", """
                        if (!entity.stopCooking[slot]) { // Paper - Add more Campfire API
        """);
        source.insert("before CampfireBlockEntity/cookTick(ServerLevel, BlockPos, BlockState, CampfireBlockEntity, RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe>)/greater_than_equal", """
                        } // Paper - Add more Campfire API
        """);
        source.replace("CampfireBlockEntity/cookTick(ServerLevel, BlockPos, BlockState, CampfireBlockEntity, RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe>)/call map", """
                            // Paper start - add recipe to cook events
                            final java.util.Optional<net.minecraft.world.item.crafting.RecipeHolder<CampfireCookingRecipe>> recipe = recipeCache.getRecipeFor(input, level);
                            ItemStack result = recipe.map(r -> r.value().assemble(input)).orElse(itemStack);
                            // Paper end - add recipe to cook events
        """);
        source.replace("CampfireBlockEntity/cookTick(ServerLevel, BlockPos, BlockState, CampfireBlockEntity, RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe>)/call getX", """
                                // CraftBukkit start - fire BlockCookEvent
                                org.bukkit.inventory.ItemStack source = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack);
                                org.bukkit.inventory.ItemStack apiResult = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(result);

                                org.bukkit.event.block.BlockCookEvent blockCookEvent = new org.bukkit.event.block.BlockCookEvent(
                                    org.bukkit.craftbukkit.block.CraftBlock.at(level, pos),
                                    source,
                                    apiResult,
                                    (org.bukkit.inventory.CookingRecipe<?>) recipe.map(RecipeHolder::toBukkitRecipe).orElse(null) // Paper - Add recipe to cook events
                                );

                                if (!blockCookEvent.callEvent()) {
                                    return;
                                }

                                apiResult = blockCookEvent.getResult();
                                result = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(apiResult);
                                // CraftBukkit end
                                // Paper start - Fix item locations dropped from campfires
                                double deviation = 0.05F * RandomSource.GAUSSIAN_SPREAD_FACTOR;
                                while (!result.isEmpty()) {
                                    net.minecraft.world.entity.item.ItemEntity droppedItem = new net.minecraft.world.entity.item.ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, result.split(level.getRandom().nextInt(21) + 10));
                                    droppedItem.setDeltaMovement(level.getRandom().triangle(0.0, deviation), level.getRandom().triangle(0.2, deviation), level.getRandom().triangle(0.0, deviation));
                                    level.addFreshEntity(droppedItem);
                                }
                                // Paper end - Fix item locations dropped from campfires
        """);
        source.insert("tail CampfireBlockEntity/loadAdditional(ValueInput)", """

                // Paper start - Add more Campfire API
                input.read("Paper.StopCooking", com.mojang.serialization.Codec.BYTE_BUFFER).ifPresent(bytes -> {
                    final boolean[] cookingState = new boolean[4];
                    for (int index = 0; bytes.hasRemaining() && index < cookingState.length; index++) {
                        cookingState[index] = bytes.get() == 1;
                    }
                    System.arraycopy(cookingState, 0, this.stopCooking, 0, Math.min(this.stopCooking.length, bytes.capacity()));
                });
                // Paper end - Add more Campfire API
        """);
        source.insert("after CampfireBlockEntity/saveAdditional(ValueOutput)/access cookingTime", """
                // Paper start - Add more Campfire API
                byte[] cookingState = new byte[4];
                for (int index = 0; index < cookingState.length; index++) {
                    cookingState[index] = (byte) (this.stopCooking[index] ? 1 : 0);
                }
                output.store("Paper.StopCooking", com.mojang.serialization.Codec.BYTE_BUFFER, java.nio.ByteBuffer.wrap(cookingState));
                // Paper end - Add more Campfire API
        """);
        source.replace("CampfireBlockEntity/placeFood(ServerLevel, LivingEntity, ItemStack)/call value", """
                        // CraftBukkit start
                        org.bukkit.event.block.CampfireStartEvent event = new org.bukkit.event.block.CampfireStartEvent(
                            org.bukkit.craftbukkit.block.CraftBlock.at(this.level, this.worldPosition),
                            org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(placeItem),
                            (org.bukkit.inventory.CampfireRecipe) recipe.get().toBukkitRecipe()
                        );
                        event.callEvent();
                        this.cookingTime[slot] = event.getTotalCookTime(); // recipe.get().value().cookingTime() -> event.getTotalCookTime()
                        // CraftBukkit end
        """);
    }
}
