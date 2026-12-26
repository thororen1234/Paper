package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityFurnace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.9.4 {
        source.insert("after use javax", """
        // CraftBukkit start
        import java.util.List;

        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.event.inventory.FurnaceBurnEvent;
        import org.bukkit.event.inventory.FurnaceSmeltEvent;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        // CraftBukkit end
        """);
        //?} else {
        /*source.insert("after package", """

        // CraftBukkit start
        import java.util.List;

        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.event.inventory.FurnaceBurnEvent;
        import org.bukkit.event.inventory.FurnaceSmeltEvent;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        // CraftBukkit end
        """);
        *///?}
        source.insert("after TileEntityFurnace/m", """

            // CraftBukkit start - add fields and methods
            private int lastTick = MinecraftServer.currentTick;
            private int maxStack = MAX_STACK;
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();

            public ItemStack[] getContents() {
                return this.items;
            }

            public void onOpen(CraftHumanEntity who) {
                transaction.add(who);
            }

            public void onClose(CraftHumanEntity who) {
                transaction.remove(who);
            }

            public List<HumanEntity> getViewers() {
                return transaction;
            }

            public void setMaxStackSize(int size) {
                maxStack = size;
            }
            // CraftBukkit end
        """);
        //? if < 1.9.4 {
        /*source.replace("head TileEntityFurnace/getMaxStackSize()", "tail TileEntityFurnace/getMaxStackSize()", """
                return maxStack; // CraftBukkit
        """);
        *///?}
        source.replace("head TileEntityFurnace/c()", "after TileEntityFurnace/c()/flag",
        //? if >= 1.9.4 {
            """
                boolean flag = (this.getBlock() == Blocks.LIT_FURNACE); // CraftBukkit - SPIGOT-844 - Check if furnace block is lit using the block instead of burn time
        """);
        //?} else {
        /*    """
                boolean flag = (this.w() == Blocks.LIT_FURNACE); // CraftBukkit - SPIGOT-844 - Check if furnace block is lit using the block instead of burn time // PAIL: Rename
        """);
        *///?}
        source.insert("before TileEntityFurnace/c()/if [1/12]",
        //? if >= 1.9.4 {
            """
                // CraftBukkit start - Use wall time instead of ticks for cooking
                int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                this.lastTick = MinecraftServer.currentTick;

                // CraftBukkit - moved from below
                if (this.isBurning() && this.canBurn()) {
                    this.cookTime += elapsedTicks;
                    if (this.cookTime >= this.cookTimeTotal) {
                        this.cookTime -= this.a(this.items[0]); // Paper
                        this.cookTimeTotal = this.a(this.items[0]);
                        this.burn();
                        flag1 = true;
                    }
                } else {
                    this.cookTime = 0;
                }
                // CraftBukkit end

        """);
        //?} else {
        /*    """
                // CraftBukkit start - Use wall time instead of ticks for cooking
                int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                this.lastTick = MinecraftServer.currentTick;

                // CraftBukkit - moved from below
                if (this.isBurning() && this.canBurn()) {
                    this.cookTime += elapsedTicks;
                    if (this.cookTime >= this.cookTimeTotal) {
                        this.cookTime = 0;
                        this.cookTimeTotal = this.a(this.items[0]);
                        this.burn();
                        flag1 = true;
                    }
                } else {
                    this.cookTime = 0;
                }
                // CraftBukkit end

        """);
        *///?}
        source.replace("head TileEntityFurnace/c()/block [2/15]", "tail TileEntityFurnace/c()/block [2/15]", """
                    this.burnTime -= elapsedTicks; // CraftBukkit - use elapsedTicks in place of constant
        """);
        source.replace("before TileEntityFurnace/c()/if [5/12]", "head TileEntityFurnace/c()/block [8/15]", """
                        // CraftBukkit start - Handle multiple elapsed ticks
                        if (this.burnTime <= 0 && this.canBurn()) { // CraftBukkit - == to <=
                            CraftItemStack fuel = CraftItemStack.asCraftMirror(this.items[1]);

                            FurnaceBurnEvent furnaceBurnEvent = new FurnaceBurnEvent(this.world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ()), fuel, fuelTime(this.items[1]));
                            this.world.getServer().getPluginManager().callEvent(furnaceBurnEvent);

                            if (furnaceBurnEvent.isCancelled()) {
                                return;
                            }

                            this.ticksForCurrentFuel = furnaceBurnEvent.getBurnTime();
                            this.burnTime += this.ticksForCurrentFuel;
                            if (this.burnTime > 0 && furnaceBurnEvent.isBurning()) {
                                // CraftBukkit end
        """);
        source.insert("before TileEntityFurnace/c()/if [9/12]", """
                        /* CraftBukkit start - Moved up
        """);
        source.insert("after TileEntityFurnace/c()/if [9/12]", """
                        */
        """);
        source.insert("after TileEntityFurnace/c()/access position",
        //? if >= 1.9.4 {
            """
                        this.invalidateBlockCache(); // CraftBukkit - Invalidate tile entity's cached block type\s
        """);
        //?} else {
        /*    """
                        this.E(); // CraftBukkit - Invalidate tile entity's cached block type // PAIL: Rename
        """);
        *///?}
        source.replace("TileEntityFurnace/canBurn()/less_than", """
                    // CraftBukkit - consider resultant count instead of current count
                    return itemstack == null ? false : (this.items[2] == null ? true : (!this.items[2].doMaterialsMatch(itemstack) ? false : (this.items[2].count + itemstack.count <= this.getMaxStackSize() && this.items[2].count < this.items[2].getMaxStackSize() ? true : this.items[2].count + itemstack.count <= itemstack.getMaxStackSize())));
        """);
        source.insert("before TileEntityFurnace/burn()/if [2/5]", """
                    // CraftBukkit start - fire FurnaceSmeltEvent
                    CraftItemStack source = CraftItemStack.asCraftMirror(this.items[0]);
                    org.bukkit.inventory.ItemStack result = CraftItemStack.asBukkitCopy(itemstack);

                    FurnaceSmeltEvent furnaceSmeltEvent = new FurnaceSmeltEvent(this.world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ()), source, result);
                    this.world.getServer().getPluginManager().callEvent(furnaceSmeltEvent);

                    if (furnaceSmeltEvent.isCancelled()) {
                        return;
                    }

                    result = furnaceSmeltEvent.getResult();
                    itemstack = CraftItemStack.asNMSCopy(result);

                    if (itemstack != null) {
                        if (this.items[2] == null) {
                            this.items[2] = itemstack;
                        } else if (CraftItemStack.asCraftMirror(this.items[2]).isSimilar(result)) {
                            this.items[2].count += itemstack.count;
                        } else {
                            return;
                        }
                    }

                    /*
        """);
        source.insert("after TileEntityFurnace/burn()/if [2/4]", """
                    */
                    // CraftBukkit end
        """);
    }
}
