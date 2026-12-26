package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerGrindstone implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access stream", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.inventory.CraftInventoryGrindstone;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        import org.bukkit.entity.Player;
        // CraftBukkit end
        // Paper start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import com.destroystokyo.paper.event.inventory.PrepareGrindstoneEvent;
        // Paper end
        """);
        source.insert("before ContainerGrindstone/resultInventory", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private Player player;

            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventoryGrindstone inventory = new CraftInventoryGrindstone(this.craftInventory, this.resultInventory);
                bukkitEntity = new CraftInventoryView(this.player, inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("after ContainerGrindstone/<init>(int, PlayerInventory, ContainerAccess)/anonymous/update()", """

                    // CraftBukkit start
                    @Override
                    public Location getLocation() {
                        return containeraccess.getLocation();
                    }
                    // CraftBukkit end
        """);
        source.replace("ContainerGrindstone/<init>(int, PlayerInventory, ContainerAccess)/anonymous/a(EntityHuman, ItemStack)/plus", """
                                world.addEntity(new EntityExperienceOrb(world, (double) blockposition.getX(), (double) blockposition.getY() + 0.5D, (double) blockposition.getZ() + 0.5D, k, org.bukkit.entity.ExperienceOrb.SpawnReason.GRINDSTONE, entityhuman)); // Paper
        """);
        source.insert("tail ContainerGrindstone/<init>(int, PlayerInventory, ContainerAccess)", """
                player = (Player) playerinventory.player.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("after ContainerGrindstone/a(IInventory)/call e", """
                    // Paper start
                    PrepareGrindstoneEvent event = new PrepareGrindstoneEvent(this.getBukkitView(), CraftItemStack.asBukkitCopy(this.resultInventory.getItem(0)));
                    event.callEvent();
                    this.resultInventory.setItem(0, CraftItemStack.asNMSCopy(event.getResult()));
                    // Paper end
        """);
        source.insert("head ContainerGrindstone/canUse(EntityHuman)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
