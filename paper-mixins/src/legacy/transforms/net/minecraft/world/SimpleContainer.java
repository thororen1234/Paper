package io.papermc.paper.transforms.net.minecraft.world;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SimpleContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "SimpleContainer/use org",
            //?} else {
            /*"after SimpleContainer/maxStack", "after SimpleContainer/bukkitOwner",
            *///?}
            """
            protected @Nullable org.bukkit.inventory.InventoryHolder bukkitOwner; // Paper - annotation
        """);
        source.insert("head SimpleContainer/getOwner()", """
                // Paper start - Add missing InventoryHolders
                if (this.bukkitOwner == null && this.bukkitOwnerCreator != null) {
                    this.bukkitOwner = this.bukkitOwnerCreator.get();
                }
                // Paper end - Add missing InventoryHolders
        """);
        source.insert("head SimpleContainer/getLocation()/block", """
                // Paper start - Fix inventories returning null Locations
                // When the block inventory does not have a tile state that implements getLocation, e. g. composters
                if (this.bukkitOwner instanceof org.bukkit.inventory.BlockInventoryHolder blockInventoryHolder) {
                    return blockInventoryHolder.getBlock().getLocation();
                }
                // When the bukkit owner is a bukkit entity, but does not implement Container itself, e. g. horses
                if (this.bukkitOwner instanceof org.bukkit.entity.Entity entity) {
                    return entity.getLocation();
                }
                // Paper end - Fix inventories returning null Locations
        """);
        source.insert("after SimpleContainer/<init>(int)", """
            // Paper start - Add missing InventoryHolders
            private @Nullable java.util.function.Supplier<? extends org.bukkit.inventory.InventoryHolder> bukkitOwnerCreator;
            public SimpleContainer(java.util.function.Supplier<? extends org.bukkit.inventory.InventoryHolder> bukkitOwnerCreator, int size) {
                this(size);
                this.bukkitOwnerCreator = bukkitOwnerCreator;
            }
            // Paper end - Add missing InventoryHolders
        """);
    }
}
