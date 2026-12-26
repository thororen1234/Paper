package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityFurnace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """
        // CraftBukkit start
        import java.util.List;

        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.event.inventory.FurnaceBurnEvent;
        import org.bukkit.event.inventory.FurnaceSmeltEvent;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        // CraftBukkit end
        """);
        source.insert("after TileEntityFurnace/m", """

            // CraftBukkit start - add fields and methods
            private int lastTick = MinecraftServer.currentTick;
            private int maxStack = MAX_STACK;
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();

            public List<ItemStack> getContents() {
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
        source.replace("head TileEntityFurnace/F_()", "after TileEntityFurnace/F_()/flag", """
                boolean flag = (this.getBlock() == Blocks.LIT_FURNACE); // CraftBukkit - SPIGOT-844 - Check if furnace block is lit using the block instead of burn time
        """);
        source.insert("before TileEntityFurnace/F_()/if [1/12]", """
                // CraftBukkit start - Use wall time instead of ticks for cooking
                int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                this.lastTick = MinecraftServer.currentTick;

                // CraftBukkit - moved from below - edited for wall time
                if (this.isBurning() && this.canBurn()) {
                    this.cookTime += elapsedTicks;
                    if (this.cookTime >= this.cookTimeTotal) {
                        this.cookTime -= this.cookTimeTotal; // Paper
                        this.cookTimeTotal = this.a((ItemStack) this.items.get(0));
                        this.burn();
                        flag1 = true;
                    }
                } else {
                    this.cookTime = 0;
                }
                // CraftBukkit end

        """);
        source.replace("TileEntityFurnace/F_()/prefix_decrement", """
                    this.burnTime -= elapsedTicks; // CraftBukkit - use elapsedTicks in place of constant
        """);
        source.replace("before TileEntityFurnace/F_()/if [5/12]", "head TileEntityFurnace/F_()/block [8/15]", """
                        // CraftBukkit start - Handle multiple elapsed ticks
                        if (this.burnTime <= 0 && this.canBurn()) { // CraftBukkit - == to <=
                            CraftItemStack fuel = CraftItemStack.asCraftMirror(itemstack);

                            FurnaceBurnEvent furnaceBurnEvent = new FurnaceBurnEvent(this.world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ()), fuel, fuelTime(itemstack));
                            this.world.getServer().getPluginManager().callEvent(furnaceBurnEvent);

                            if (furnaceBurnEvent.isCancelled()) {
                                return;
                            }

                            this.ticksForCurrentFuel = furnaceBurnEvent.getBurnTime();
                            this.burnTime += this.ticksForCurrentFuel;
                            if (this.burnTime > 0 && furnaceBurnEvent.isBurning()) {
                                // CraftBukkit end
        """);
        source.insert("before TileEntityFurnace/F_()/if [9/12]", """
                        /* CraftBukkit start - Moved up
        """);
        source.insert("after TileEntityFurnace/F_()/if [9/12]", """
                        */
        """);
        source.insert("after TileEntityFurnace/F_()/access position", """
                        this.invalidateBlockCache(); // CraftBukkit - Invalidate tile entity's cached block type\s
        """);
        source.replace("TileEntityFurnace/canBurn()/less_than", """
                        // CraftBukkit - consider resultant count instead of current count
                        return itemstack1.isEmpty() ? true : (!itemstack1.doMaterialsMatch(itemstack) ? false : (itemstack1.getCount() + itemstack.getCount() <= this.getMaxStackSize() && itemstack1.getCount() + itemstack.getCount() < itemstack1.getMaxStackSize() ? true : itemstack1.getCount() + itemstack.getCount() <= itemstack.getMaxStackSize()));
        """);
        source.insert("before TileEntityFurnace/burn()/if [2/4]", """
                    // CraftBukkit start - fire FurnaceSmeltEvent
                    CraftItemStack source = CraftItemStack.asCraftMirror(itemstack);
                    org.bukkit.inventory.ItemStack result = CraftItemStack.asBukkitCopy(itemstack1);

                    FurnaceSmeltEvent furnaceSmeltEvent = new FurnaceSmeltEvent(this.world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ()), source, result);
                    this.world.getServer().getPluginManager().callEvent(furnaceSmeltEvent);

                    if (furnaceSmeltEvent.isCancelled()) {
                        return;
                    }

                    result = furnaceSmeltEvent.getResult();
                    itemstack1 = CraftItemStack.asNMSCopy(result);

                    if (!itemstack1.isEmpty()) {
                        if (itemstack2.isEmpty()) {
                            this.items.set(2, itemstack1.cloneItemStack());
                        } else if (CraftItemStack.asCraftMirror(itemstack2).isSimilar(result)) {
                            itemstack2.add(itemstack1.getCount());
                        } else {
                            return;
                        }
                    }

                    /*
        """);
        source.insert("after TileEntityFurnace/burn()/if [2/3]", """
                    */
                    // CraftBukkit end
        """);
    }
}
