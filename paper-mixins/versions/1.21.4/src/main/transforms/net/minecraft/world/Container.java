package io.papermc.paper.transforms.net.minecraft.world;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Container implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Container/getMaxStackSize()", """
            int getMaxStackSize(); // CraftBukkit
        """);
        source.insert("tail Container", """

            // CraftBukkit start
            java.util.List<ItemStack> getContents();

            void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player);

            void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player);

            java.util.List<org.bukkit.entity.HumanEntity> getViewers();

            org.bukkit.inventory.@org.jetbrains.annotations.Nullable InventoryHolder getOwner();

            void setMaxStackSize(int size);

            org.bukkit.Location getLocation();

            int MAX_STACK = Item.ABSOLUTE_MAX_STACK_SIZE;
            // CraftBukkit end
        """);
    }
}
