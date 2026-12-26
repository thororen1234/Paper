package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMinecartContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import java.util.List;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.inventory.InventoryHolder;
        // CraftBukkit end
        """);
        source.replace("after EntityMinecartContainer/b", "after EntityMinecartContainer/c", """
            private MinecraftKey c; public MinecraftKey getLootTableKey() { return c; } public void setLootTable(MinecraftKey key) { c = key; } // Paper - OBFHELPER
        """);
        source.insert("after EntityMinecartContainer/lootTableSeed", """

            // CraftBukkit start
            { lootableData = new com.destroystokyo.paper.loottable.PaperLootableInventoryData(new com.destroystokyo.paper.loottable.PaperMinecartLootableInventory(this)); } // Paper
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
                this.items = NonNullList.a(this.getSize(), ItemStack.a); // CraftBukkit - SPIGOT-3513
        """);
        source.replace("EntityMinecartContainer/<init>(EntityTypes<?>, double, double, double, World)/call a", """
                this.items = NonNullList.a(this.getSize(), ItemStack.a); // CraftBukkit - SPIGOT-3513
        """);
        source.replace("head EntityMinecartContainer/getMaxStackSize()", "tail EntityMinecartContainer/getMaxStackSize()", """
                return maxStack; // CraftBukkit
        """);
        source.insert("after EntityMinecartContainer/b(NBTTagCompound)/call b", """
                lootableData.saveNbt(nbttagcompound); // Paper
        """);
        source.replace("after EntityMinecartContainer/b(NBTTagCompound)/if [2/2]", "before EntityMinecartContainer/b(NBTTagCompound)/call a", """
                } if (true) { // Paper - Always save the items, Table may stick around
        """);
        source.insert("before EntityMinecartContainer/a(NBTTagCompound)/call getSize", """
                lootableData.loadNbt(nbttagcompound); // Paper
        """);
        source.replace("after EntityMinecartContainer/a(NBTTagCompound)/call getLong", "before EntityMinecartContainer/a(NBTTagCompound)/call b", """
                } if (true) { // Paper - always load the items, table may still remain
        """);
        source.replace("head EntityMinecartContainer/f(EntityHuman)", "before EntityMinecartContainer/f(EntityHuman)/loottable", """
                if (lootableData.shouldReplenish(entityhuman) && this.world.getMinecraftServer() != null) { // Paper
        """);
        source.replace("before EntityMinecartContainer/f(EntityHuman)/assignment [1/3]", "before EntityMinecartContainer/f(EntityHuman)/random", """
                    lootableData.processRefill(entityhuman); // Paper
        """);
    }
}
