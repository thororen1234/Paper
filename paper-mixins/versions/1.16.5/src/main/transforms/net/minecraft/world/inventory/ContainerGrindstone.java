package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerGrindstone implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerGrindstone", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.inventory.CraftInventoryGrindstone;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        import org.bukkit.entity.Player;
        // CraftBukkit end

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
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, 2); // Paper
        """);
        source.replace("after ContainerGrindstone/e()/call e", "after ContainerGrindstone/e()/call matches", """
                            if (!ItemStack.matches(itemstack, itemstack1) || itemstack2.getMaxStackSize() == 1) { // Paper - add max stack size check
        """);
        source.replace("before ContainerGrindstone/e()/assignment [3/5]", "tail ContainerGrindstone/e()/block [6/9]", """
                            b0 = 2; // Paper - the problem line for above change, causing over-stacking
        """);
        source.insert("head ContainerGrindstone/canUse(EntityHuman)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
