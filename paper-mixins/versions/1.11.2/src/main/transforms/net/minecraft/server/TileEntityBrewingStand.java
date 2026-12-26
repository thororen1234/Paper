package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityBrewingStand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Iterator", """

        // CraftBukkit start
        import java.util.List;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.event.inventory.BrewEvent;
        import org.bukkit.event.inventory.BrewingStandFuelEvent;
        // CraftBukkit end
        """);
        source.insert("after TileEntityBrewingStand/m", """
            // CraftBukkit start - add fields and methods
            private int lastTick = MinecraftServer.currentTick;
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

            public List<ItemStack> getContents() {
                return this.items;
            }

            public void setMaxStackSize(int size) {
                maxStack = size;
            }
            // CraftBukkit end
        """);
        source.replace("after TileEntityBrewingStand/F_()/less_than_equal", "after TileEntityBrewingStand/F_()/call subtract", """
                    // CraftBukkit start
                    BrewingStandFuelEvent event = new BrewingStandFuelEvent(world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ()), CraftItemStack.asCraftMirror(itemstack), 20);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return;
                    }

                    this.m = event.getFuelPower(); // PAIL fuelLevel
                    if (this.m > 0 && event.isConsuming()) {
                        itemstack.subtract(1);
                    }
                    // CraftBukkit end
        """);
        source.insert("before TileEntityBrewingStand/F_()/use flag1", """
                // CraftBukkit start - Use wall time instead of ticks for brewing
                int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                this.lastTick = MinecraftServer.currentTick;

        """);
        source.replace("after TileEntityBrewingStand/F_()/use flag1", "after TileEntityBrewingStand/F_()/flag2", """
                    this.brewTime -= elapsedTicks;
                    boolean flag2 = this.brewTime <= 0; // == -> <=
                    // CraftBukkit end
        """);
        source.insert("after TileEntityBrewingStand/p()/itemstack", """
                // CraftBukkit start
                if (getOwner() != null) {
                    BrewEvent event = new BrewEvent(world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ()), (org.bukkit.inventory.BrewerInventory) this.getOwner().getInventory(), this.m);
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
        source.replace("TileEntityBrewingStand/b(int, ItemStack)/conditional_or", """
                    return i == 4 ? item == Items.BLAZE_POWDER : (item == Items.POTION || item == Items.SPLASH_POTION || item == Items.LINGERING_POTION || item == Items.GLASS_BOTTLE) && this.getItem(i).isEmpty(); // CraftBukkit - MC-111753
        """);
    }
}
