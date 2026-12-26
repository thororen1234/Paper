package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityBrewingStand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import java.util.List;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.event.inventory.BrewEvent;
        // CraftBukkit end
        """);
        source.insert("after TileEntityBrewingStand/m", """
            private int lastTick = MinecraftServer.currentTick; // CraftBukkit - add field
        """);
        source.insert("head TileEntityBrewingStand/<init>()", """

            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = 64;

            public void onOpen(CraftHumanEntity who) {
                transaction.add(who);
            }

            public void onClose(CraftHumanEntity who) {
                transaction.remove(who);
            }

            public List<HumanEntity> getViewers() {
                return transaction;
            }

            public ItemStack[] getContents() {
                return this.items;
            }

            public void setMaxStackSize(int size) {
                maxStack = size;
            }
            // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.10.2 {
            "before TileEntityBrewingStand/E_()/use flag1",
            //?} else {
            /*"before TileEntityBrewingStand/c()/use flag1",
            *///?}
            """
                // CraftBukkit start - Use wall time instead of ticks for brewing
                int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                this.lastTick = MinecraftServer.currentTick;

        """);
        source.replace(
            //? if >= 1.10.2 {
            "after TileEntityBrewingStand/E_()/use flag1", "after TileEntityBrewingStand/E_()/flag2",
            //?} else {
            /*"after TileEntityBrewingStand/c()/use flag1", "after TileEntityBrewingStand/c()/flag2",
            *///?}
            """
                    this.brewTime -= elapsedTicks;
                    boolean flag2 = this.brewTime <= 0; // == -> <=
                    // CraftBukkit end
        """);
        source.insert("after TileEntityBrewingStand/o()/itemstack", """
                // CraftBukkit start
                if (getOwner() != null) {
                    BrewEvent event = new BrewEvent(world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ()), (org.bukkit.inventory.BrewerInventory) this.getOwner().getInventory());
                    org.bukkit.Bukkit.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }
                }
                // CraftBukkit end
        """);
        source.replace("head TileEntityBrewingStand/getMaxStackSize()", "tail TileEntityBrewingStand/getMaxStackSize()", """
                return this.maxStack; // CraftBukkit
        """);
    }
}
