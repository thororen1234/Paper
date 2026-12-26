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
        """);
        source.replace("before EntityMinecartContainer", "head EntityMinecartContainer",
        //? if >= 1.12.2 {
            """
        import com.destroystokyo.paper.HopperPusher; // Paper
        import com.destroystokyo.paper.loottable.CraftLootableInventoryData; // Paper
        import com.destroystokyo.paper.loottable.CraftLootableInventory; // Paper
        import com.destroystokyo.paper.loottable.LootableInventory; // Paper
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.inventory.InventoryHolder;
        // CraftBukkit end

        // Paper start - push into hoppers
        public abstract class EntityMinecartContainer extends EntityMinecartAbstract implements ITileInventory, ILootable, CraftLootableInventory, HopperPusher { // Paper - CraftLootableInventory
            @Override
            public boolean acceptItem(TileEntityHopper hopper) {
                return TileEntityHopper.acceptItem(hopper, this);
            }

            @Override
            public void B_() {
                super.B_();
                tryPutInHopper();
            }

            @Override
            public void inactiveTick() {
                super.inactiveTick();
                tryPutInHopper();
            }
            // Paper end
        """);
        //?} else {
        /*    """
        import com.destroystokyo.paper.HopperPusher; // Paper
        import com.destroystokyo.paper.loottable.CraftLootableInventoryData; // Paper
        import com.destroystokyo.paper.loottable.CraftLootableInventory; // Paper
        import com.destroystokyo.paper.loottable.LootableInventory; // Paper
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.inventory.InventoryHolder;
        // CraftBukkit end

        // Paper start - push into hoppers
        public abstract class EntityMinecartContainer extends EntityMinecartAbstract implements ITileInventory, ILootable, CraftLootableInventory, HopperPusher { // Paper - CraftLootableInventory
            @Override
            public boolean acceptItem(TileEntityHopper hopper) {
                return TileEntityHopper.acceptItem(hopper, this);
            }

            @Override
            public void A_() {
                super.A_();
                tryPutInHopper();
            }

            @Override
            public void inactiveTick() {
                super.inactiveTick();
                tryPutInHopper();
            }
            // Paper end
        """);
        *///?}
        source.replace("after EntityMinecartContainer/c", "after EntityMinecartContainer/d", """
            private long d;public long getLootTableSeed() { return d; } // Paper - OBFHELPER

            // CraftBukkit start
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
        //? if >= 1.12.2 {
        source.replace("EntityMinecartContainer/<init>(World)/call a", """
                this.items = NonNullList.a(this.getSize(), ItemStack.a); // CraftBukkit - SPIGOT-3513
        """);
        source.replace("EntityMinecartContainer/<init>(World, double, double, double)/call a", """
                this.items = NonNullList.a(this.getSize(), ItemStack.a); // CraftBukkit - SPIGOT-3513
        """);
        //?}
        source.replace("head EntityMinecartContainer/getMaxStackSize()", "tail EntityMinecartContainer/getMaxStackSize()", """
                return maxStack; // CraftBukkit
        """);
        source.insert("after EntityMinecartContainer/b(NBTTagCompound)/call b", """
                lootableData.saveNbt(nbttagcompound); // Paper
        """);
        source.replace("after EntityMinecartContainer/b(NBTTagCompound)/if [2/2]", "before EntityMinecartContainer/b(NBTTagCompound)/call a", """
                } if (true) { // Paper - Always save the items, Table may stick around
        """);
        //? if >= 1.12.2 {
        source.insert("before EntityMinecartContainer/a(NBTTagCompound)/call getSize", """
                lootableData.loadNbt(nbttagcompound); // Paper
        """);
        //?}
        source.replace("after EntityMinecartContainer/a(NBTTagCompound)/call getLong", "before EntityMinecartContainer/a(NBTTagCompound)/call b", """
                } if (true) { // Paper - always load the items, table may still remain
        """);
        source.replace(
            //? if >= 1.12.2 {
            "head EntityMinecartContainer/f(EntityHuman)", "before EntityMinecartContainer/f(EntityHuman)/loottable",
            //?} else {
            /*"head EntityMinecartContainer/f(EntityHuman)", "before EntityMinecartContainer/f(EntityHuman)/call ak",
            *///?}
            """
                if (lootableData.shouldReplenish(entityhuman)) { // Paper
        """);
        source.replace("before EntityMinecartContainer/f(EntityHuman)/assignment [1/3]", "before EntityMinecartContainer/f(EntityHuman)/random", """
                    lootableData.processRefill(entityhuman); // Paper
        """);
        source.insert("before EntityMinecartContainer/a(MinecraftKey, long)", """
            public void setLootTable(MinecraftKey key, long seed) { a(key, seed);} // Paper - OBFHELPER
        """);
        source.insert("before EntityMinecartContainer/b()", """

            public MinecraftKey getLootTableKey() { return b(); } // Paper - OBFHELPER
        """);
        source.insert("tail EntityMinecartContainer", """

            // Paper start
            private final CraftLootableInventoryData lootableData = new CraftLootableInventoryData(this);

            @Override
            public CraftLootableInventoryData getLootableData() {
                return lootableData;
            }

            @Override
            public LootableInventory getAPILootableInventory() {
                return (LootableInventory) this.getBukkitEntity();
            }

            @Override
            public World getNMSWorld() {
                return this.world;
            }

            public String getLootTableName() {
                final MinecraftKey key = getLootTableKey();
                return key != null ? key.toString() : null;
            }

            @Override
            public String setLootTable(String name, long seed) {
                String prev = getLootTableName();
                setLootTable(new MinecraftKey(name), seed);
                return prev;
            }

            @Override
            public void clearLootTable() {
                //noinspection RedundantCast
                this.c = (MinecraftKey) null;
            }
            // Paper end
        """);
    }
}
