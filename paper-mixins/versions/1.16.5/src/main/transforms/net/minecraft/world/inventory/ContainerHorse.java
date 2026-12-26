package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerHorse", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        import org.bukkit.inventory.InventoryView;
        // CraftBukkit end

        """);
        source.insert("before ContainerHorse/<init>(int, PlayerInventory, IInventory, EntityHorseAbstract)", """
            // CraftBukkit start
            org.bukkit.craftbukkit.inventory.CraftInventoryView bukkitEntity;
            PlayerInventory player;

            @Override
            public InventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                return bukkitEntity = new CraftInventoryView(player.player.getBukkitEntity(), c.getOwner().getInventory(), this);
            }

        """);
        source.insert("after ContainerHorse/<init>(int, PlayerInventory, IInventory, EntityHorseAbstract)/call super", """
                player = playerinventory;
                // CraftBukkit end
        """);
        source.replace("head ContainerHorse/canUse(EntityHuman)/block", "tail ContainerHorse/canUse(EntityHuman)", """
                return this.c.a(entityhuman) && (this.d.isAlive() && this.d.valid) && this.d.g((Entity) entityhuman) < 8.0F; // Paper - Fix MC-161754
        """);
    }
}
