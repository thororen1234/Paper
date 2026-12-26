package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.TileEntityFurnaceEdits;

public final class TileEntityFurnace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import java.util.List;

        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.event.inventory.FurnaceBurnEvent;
        import org.bukkit.event.inventory.FurnaceSmeltEvent;
        // CraftBukkit end
        """);
        source.insert("before TileEntityFurnace/cookTime", """
            public double cookSpeedMultiplier = 1.0; // Paper - cook speed multiplier API
        """);
        source.insert("after TileEntityFurnace/p()", """

            // CraftBukkit start - add fields and methods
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
        source.replace("after TileEntityFurnace/load(NBTTagCompound)/parenthesized", "after TileEntityFurnace/load(NBTTagCompound)/access l", """
                    this.l = MCUtil.getBaseComponentFromNbt("CustomName", nbttagcompound); // Paper - Catch ParseException
        """);
        source.insert("tail TileEntityFurnace/load(NBTTagCompound)", """
                // Paper start - cook speed API
                if (nbttagcompound.hasKey("Paper.CookSpeedMultiplier")) {
                    this.cookSpeedMultiplier = nbttagcompound.getDouble("Paper.CookSpeedMultiplier");
                }
                // Paper end
        """);
        source.insert("before TileEntityFurnace/save(NBTTagCompound)/access items", """
                nbttagcompound.setDouble("Paper.CookSpeedMultiplier", this.cookSpeedMultiplier); // Paper - cook speed multiplier API
        """);
        source.replace("TileEntityFurnace/tick()/call fuelTime", """
                            // CraftBukkit start
                            CraftItemStack fuel = CraftItemStack.asCraftMirror(itemstack);

                            FurnaceBurnEvent furnaceBurnEvent = new FurnaceBurnEvent(CraftBlock.at(this.world, this.position), fuel, fuelTime(itemstack));
                            this.world.getServer().getPluginManager().callEvent(furnaceBurnEvent);

                            if (furnaceBurnEvent.isCancelled()) {
                                return;
                            }

                            this.burnTime = furnaceBurnEvent.getBurnTime();
        """);
        source.replace("after TileEntityFurnace/tick()/access ticksForCurrentFuel", "head TileEntityFurnace/tick()/block [8/15]", """
                            if (this.isBurning() && furnaceBurnEvent.isBurning()) {
                                // CraftBukkit end
        """);
        source.replace("before TileEntityFurnace/tick()/prefix_increment", "head TileEntityFurnace/tick()/block [12/15]", """
                            this.cookTime += cookSpeedMultiplier; // Paper - cook speed multiplier API
                            if (this.cookTime >= this.cookTimeTotal) { // Paper - cook speed multiplier API
        """);
        source.replace("head TileEntityFurnace/s()", "after TileEntityFurnace/s()/call b", """
                FurnaceRecipe furnacerecipe = (this.hasWorld()) ? (FurnaceRecipe) this.world.getCraftingManager().b(this, this.world) : null; // CraftBukkit - SPIGOT-4302
        """);
        TileEntityFurnaceEdits.fireSmeltEvent(source, "before TileEntityFurnace/burn(IRecipe)/if [2/5]");
        source.insert("after TileEntityFurnace/burn(IRecipe)/if [2/4]", """
                    */
                    // CraftBukkit end
        """);
    }
}
