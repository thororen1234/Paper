package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketDataSerializer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PacketDataSerializer", """
        import org.bukkit.craftbukkit.inventory.CraftItemStack; // CraftBukkit

        """);
        source.insert("before PacketDataSerializer/a(int)", """
            public static int countBytes(int i) { return PacketDataSerializer.a(i); } // Paper - OBFHELPER
        """);
        source.replace("head PacketDataSerializer/a(Class<T>)", "tail PacketDataSerializer/a(Class<T>)",
        //? if >= 1.14.4 {
            """
                return ((T[]) oclass.getEnumConstants())[this.i()]; // CraftBukkit - fix decompile error
        """);
        //?} else {
        /*    """
                return ((T[]) oclass.getEnumConstants())[this.g()]; // CraftBukkit - fix decompile error
        """);
        source.insert("before PacketDataSerializer/g()", """
            public int readVarInt() { return this.g(); } // Paper - OBFHELPER
        """);
        *///?}
        source.insert("before PacketDataSerializer/i()",
        //? if >= 1.14.4 {
            """
            public int readVarInt() { return i(); } // Paper - OBFHELPER
        """);
        source.insert("before PacketDataSerializer/k()", """
            public UUID readUUID() { return k(); } // Paper - OBFHELPER
        """);
        //?} else {
        /*    """
            public UUID readUUID() { return this.i(); } // Paper - OBFHELPER
        """);
        *///?}
        source.replace("after PacketDataSerializer/a(NBTTagCompound)/call a", "before PacketDataSerializer/a(NBTTagCompound)/throw", """
                    } catch (Exception ioexception) { // CraftBukkit - IOException -> Exception
        """);
        source.replace("head PacketDataSerializer/a(ItemStack)", "after PacketDataSerializer/a(ItemStack)/call isEmpty", """
                if (itemstack.isEmpty() || itemstack.getItem() == null) { // CraftBukkit - NPE fix itemstack.getItem()
        """);
        source.insert(
            //? if >= 1.14.4 {
            "after PacketDataSerializer/a(ItemStack)/call m",
            //?} else {
            /*"after PacketDataSerializer/a(ItemStack)/call n",
            *///?}
            """
                        // Spigot start - filter
                        itemstack = itemstack.cloneItemStack();
                        CraftItemStack.setItemMeta(itemstack, CraftItemStack.getItemMeta(itemstack));
                        // Spigot end
        """);
        source.insert("after PacketDataSerializer/a(ItemStack)/assignment", """
                        // Paper start
                        if (nbttagcompound != null && nbttagcompound.hasKeyOfType("SkullOwner", 10)) {
                            NBTTagCompound owner = nbttagcompound.getCompound("SkullOwner");
                            if (owner.hasKey("Id")) {
                                nbttagcompound.setString("SkullOwnerOrig", owner.getString("Id"));
                                TileEntitySkull.sanitizeUUID(owner);
                            }
                        }
                        // Paper end
        """);
        source.insert(
            //? if >= 1.14.4 {
            "after PacketDataSerializer/m()/call l",
            //?} else {
            /*"after PacketDataSerializer/k()/call j",
            *///?}
            """
                    // CraftBukkit start
                    if (itemstack.getTag() != null) {
                        // Paper start - Fix skulls of same owner - restore orig ID since we changed it on send to client
                        if (itemstack.tag.hasKey("SkullOwnerOrig")) {
                            NBTTagCompound owner = itemstack.tag.getCompound("SkullOwner");
                            String ownerOrig = itemstack.tag.getString("SkullOwnerOrig");
                            if (!owner.isEmpty() && !ownerOrig.isEmpty()) {
                                owner.setString("Id", ownerOrig);
                            }
                            itemstack.tag.remove("SkullOwnerOrig");
                        }
                        // Paper end
                        CraftItemStack.setItemMeta(itemstack, CraftItemStack.getItemMeta(itemstack));
                    }
                    // CraftBukkit end
        """);
        source.insert("before PacketDataSerializer/e(int)", """
            public String readUTF(int maxLength) { return this.e(maxLength); } // Paper - OBFHELPER
        """);
    }
}
