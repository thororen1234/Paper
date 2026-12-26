package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InventoryEnderChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before InventoryEnderChest", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.inventory.InventoryHolder;
        // CraftBukkit end

        """);
        source.insert("after InventoryEnderChest/a", """
            // CraftBukkit start
            private final EntityHuman owner;
        """);
        source.replace("before InventoryEnderChest/<init>()", "head InventoryEnderChest/<init>()", """
            public InventoryHolder getBukkitOwner() {
                return owner.getBukkitEntity();
            }

            @Override
            public Location getLocation() {
                return this.a != null ? new Location(this.a.getWorld().getWorld(), this.a.getPosition().getX(), this.a.getPosition().getY(), this.a.getPosition().getZ()) : null;
            }

            public InventoryEnderChest(EntityHuman owner) {
        """);
        source.insert("tail InventoryEnderChest/<init>()", """
                this.owner = owner;
                // CraftBukkit end
        """);
    }
}
