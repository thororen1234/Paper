package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityCampfire implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access ItemStack", """
        import net.minecraft.world.entity.item.EntityItem;
        """);
        source.insert("after access state", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.block.BlockCookEvent;
        // CraftBukkit end
        """);
        source.replace("after TileEntityCampfire/h()/new_array", "before TileEntityCampfire/h()/return", """
                            // Paper start
                            Optional<RecipeCampfire> recipe = this.world.getCraftingManager().craft(Recipes.CAMPFIRE_COOKING, inventorysubcontainer, this.world);
                            ItemStack itemstack1 = (ItemStack) recipe.map((recipecampfire) -> {
                                // Paper end
        """);
        source.replace("TileEntityCampfire/h()/call getX", """
                            // CraftBukkit start - fire BlockCookEvent
                            CraftItemStack source = CraftItemStack.asCraftMirror(itemstack);
                            org.bukkit.inventory.ItemStack result = CraftItemStack.asBukkitCopy(itemstack1);

                            BlockCookEvent blockCookEvent = new BlockCookEvent(CraftBlock.at(this.world, this.position), source, result, (org.bukkit.inventory.CookingRecipe<?>) recipe.map(RecipeCampfire::toBukkitRecipe).orElse(null)); // Paper
                            this.world.getServer().getPluginManager().callEvent(blockCookEvent);

                            if (blockCookEvent.isCancelled()) {
                                return;
                            }

                            result = blockCookEvent.getResult();
                            itemstack1 = CraftItemStack.asNMSCopy(result);
                            // CraftBukkit end
                            // Paper start
                            EntityItem droppedItem = new EntityItem(this.world, blockposition.getX() + 0.5D, blockposition.getY() + 0.5D, blockposition.getZ() + 0.5D, itemstack1.cloneAndSubtract(this.world.random.nextInt(21) + 10));
                            droppedItem.setMot(this.world.random.nextGaussian() * 0.05D, this.world.random.nextGaussian() * 0.05D + 0.2D, this.world.random.nextGaussian() * 0.05D);
                            this.world.addEntity(droppedItem);
                            // Paper end
        """);
    }
}
