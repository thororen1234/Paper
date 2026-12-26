package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMinecartContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityMinecartContainer", """
        // CraftBukkit start
        import java.util.List;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.inventory.InventoryHolder;
        // CraftBukkit end

        """);
        source.insert("before EntityMinecartContainer/<init>(EntityTypes<?>, World)", """
            // CraftBukkit start
            { this.lootableData = new com.destroystokyo.paper.loottable.PaperLootableInventoryData(new com.destroystokyo.paper.loottable.PaperMinecartLootableInventory(this)); } // Paper
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;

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

            public InventoryHolder getOwner() {
                org.bukkit.entity.Entity cart = getBukkitEntity();
                if(cart instanceof InventoryHolder) return (InventoryHolder) cart;
                return null;
            }

            @Override
            public int getMaxStackSize() {
                return maxStack;
            }

            public void setMaxStackSize(int size) {
                maxStack = size;
            }

            @Override
            public Location getLocation() {
                return getBukkitEntity().getLocation();
            }
            // CraftBukkit end

        """);
        source.replace("EntityMinecartContainer/<init>(EntityTypes<?>, World)/call a", """
                this.items = NonNullList.a(this.getSize(), ItemStack.b); // CraftBukkit - SPIGOT-3513
        """);
        source.replace("EntityMinecartContainer/<init>(EntityTypes<?>, double, double, double, World)/call a", """
                this.items = NonNullList.a(this.getSize(), ItemStack.b); // CraftBukkit - SPIGOT-3513
        """);
        source.insert("after EntityMinecartContainer/saveData(NBTTagCompound)/call saveData", """
                this.lootableData.saveNbt(nbttagcompound); // Paper
        """);
        source.replace("after EntityMinecartContainer/saveData(NBTTagCompound)/if [2/2]", "before EntityMinecartContainer/saveData(NBTTagCompound)/call a", """
                } if (true) { // Paper - Always save the items, Table may stick around
        """);
        source.insert("before EntityMinecartContainer/loadData(NBTTagCompound)/call a", """
                this.lootableData.loadNbt(nbttagcompound); // Paper
        """);
        source.replace("after EntityMinecartContainer/loadData(NBTTagCompound)/call getLong", "before EntityMinecartContainer/loadData(NBTTagCompound)/call b", """
                } if (true) { // Paper - always load the items, table may still remain
        """);
        source.replace("head EntityMinecartContainer/d(EntityHuman)", "before EntityMinecartContainer/d(EntityHuman)/loottable", """
                if (this.lootableData.shouldReplenish(entityhuman) && this.world.getMinecraftServer() != null) { // Paper
        """);
        source.replace("EntityMinecartContainer/d(EntityHuman)/assignment", """
                    //this.lootTable = null; // Paper
                    this.lootableData.processRefill(entityhuman); // Paper
        """);
    }
}
