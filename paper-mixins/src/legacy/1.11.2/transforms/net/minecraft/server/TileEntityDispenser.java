package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityDispenser implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Random", """
        // CraftBukkit start
        import java.util.List;

        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end
        """);
        source.insert("after TileEntityDispenser/items", """

            // CraftBukkit start - add fields and methods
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

            public void setMaxStackSize(int size) {
                maxStack = size;
            }
            // CraftBukkit end
        """);
        //? if >= 1.13.2 {
        source.replace("after TileEntityDispenser/load(NBTTagCompound)/int_literal", "after TileEntityDispenser/load(NBTTagCompound)/call getString", """
                    this.i = MCUtil.getBaseComponentFromNbt("CustomName", nbttagcompound); // Paper - Catch ParseException
        """);
        //?}
        source.replace("head TileEntityDispenser/getMaxStackSize()", "tail TileEntityDispenser/getMaxStackSize()", """
                return maxStack; // CraftBukkit
        """);
    }
}
