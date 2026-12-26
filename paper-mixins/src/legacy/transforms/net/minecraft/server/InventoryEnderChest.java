package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InventoryEnderChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.Location;
        import org.bukkit.inventory.InventoryHolder;
        """);
        source.replace("InventoryEnderChest/a", """
            private TileEntityEnderChest a; public TileEntityEnderChest getTileEntity() { return a; } // Paper - OBFHELPER
            // CraftBukkit start
            private final EntityHuman owner;
        """);
        source.replace("before InventoryEnderChest/<init>()", "head InventoryEnderChest/<init>()", """
            public InventoryHolder getBukkitOwner() {
                return owner.getBukkitEntity();
            }

            @Override
            public Location getLocation() {
                if (getTileEntity() == null) return null; // Paper - return null if there is no TE bound (opened by plugin)
                return new Location(this.a.getWorld().getWorld(), this.a.getPosition().getX(), this.a.getPosition().getY(), this.a.getPosition().getZ());
            }

            public InventoryEnderChest(EntityHuman owner) {
        """);
        source.insert("tail InventoryEnderChest/<init>()", """
                this.owner = owner;
                // CraftBukkit end
        """);
    }
}
