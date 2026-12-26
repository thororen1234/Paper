package io.papermc.paper.transforms.net.minecraft.world;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IInventory implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access ItemStack", """

        // CraftBukkit start
        import net.minecraft.world.item.crafting.IRecipe;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        // CraftBukkit end
        """);
        source.replace("IInventory/getMaxStackSize()", """
            int getMaxStackSize(); // CraftBukkit
        """);
        source.insert("tail IInventory", """

            // CraftBukkit start
            java.util.List<ItemStack> getContents();

            void onOpen(CraftHumanEntity who);

            void onClose(CraftHumanEntity who);

            java.util.List<org.bukkit.entity.HumanEntity> getViewers();

            org.bukkit.inventory.InventoryHolder getOwner();

            void setMaxStackSize(int size);

            org.bukkit.Location getLocation();

            default IRecipe getCurrentRecipe() {
                return null;
            }

            default void setCurrentRecipe(IRecipe recipe) {
            }

            int MAX_STACK = 64;
            // CraftBukkit end
        """);
    }
}
