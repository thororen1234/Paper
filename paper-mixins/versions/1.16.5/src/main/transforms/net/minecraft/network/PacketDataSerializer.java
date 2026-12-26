package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketDataSerializer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access DataInput", """
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        """);
        source.insert("after access ItemStack", """
        import net.minecraft.world.level.block.entity.TileEntitySkull;
        """);
        source.insert("after access Vec3D", """

        import org.bukkit.craftbukkit.inventory.CraftItemStack; // CraftBukkit
        """);
        source.insert("after PacketDataSerializer/a", """
            public java.util.Locale adventure$locale; // Paper
        """);
        source.insert("before PacketDataSerializer/a(int)", """
            public static int countBytes(int i) { return PacketDataSerializer.a(i); } // Paper - OBFHELPER
        """);
        source.insert("before PacketDataSerializer/a(IChatBaseComponent)", """
            // Paper start
            public PacketDataSerializer writeComponent(final net.kyori.adventure.text.Component component) {
                return this.writeUtf(PaperAdventure.asJsonString(component, this.adventure$locale), 262144);
            }

            @Deprecated
            public PacketDataSerializer writeComponent(final net.md_5.bungee.api.chat.BaseComponent[] component) {
                return this.writeUtf(net.md_5.bungee.chat.ComponentSerializer.toString(component), 262144);
            }
            // Paper end

        """);
        source.replace("head PacketDataSerializer/a(IChatBaseComponent)", "tail PacketDataSerializer/a(IChatBaseComponent)", """
                //return this.a(IChatBaseComponent.ChatSerializer.a(ichatbasecomponent), 262144); // Paper - comment
                return this.writeUtf(PaperAdventure.asJsonString(ichatbasecomponent, this.adventure$locale), 262144); // Paper
        """);
        source.replace("head PacketDataSerializer/a(Class<T>)", "tail PacketDataSerializer/a(Class<T>)", """
                return ((T[]) oclass.getEnumConstants())[this.i()]; // CraftBukkit - fix decompile error
        """);
        source.insert("before PacketDataSerializer/i()", """
            public int readVarInt() { return i(); } // Paper - OBFHELPER
        """);
        source.insert("before PacketDataSerializer/k()", """
            public UUID readUUID() { return k(); } // Paper - OBFHELPER
        """);
        source.replace("after PacketDataSerializer/a(NBTTagCompound)/call a", "before PacketDataSerializer/a(NBTTagCompound)/throw", """
                    } catch (Exception ioexception) { // CraftBukkit - IOException -> Exception
        """);
        source.replace("head PacketDataSerializer/a(ItemStack)", "after PacketDataSerializer/a(ItemStack)/call isEmpty", """
                if (itemstack.isEmpty() || itemstack.getItem() == null) { // CraftBukkit - NPE fix itemstack.getItem()
        """);
        source.insert("after PacketDataSerializer/a(ItemStack)/call n", """
                        // Spigot start - filter
                        itemstack = itemstack.cloneItemStack();
                        //CraftItemStack.setItemMeta(itemstack, CraftItemStack.getItemMeta(itemstack)); // Paper - This is no longer needed due to NBT being supported
                        // Spigot end
        """);
        source.insert("after PacketDataSerializer/a(ItemStack)/assignment", """
                        // Paper start
                        if (nbttagcompound != null && nbttagcompound.hasKeyOfType("SkullOwner", 10)) {
                            NBTTagCompound owner = nbttagcompound.getCompound("SkullOwner");
                            if (owner.hasUUID("Id")) {
                                nbttagcompound.setUUID("SkullOwnerOrig", owner.getUUID("Id"));
                                TileEntitySkull.sanitizeUUID(owner);
                            }
                        }
                        // Paper end
        """);
        source.insert("after PacketDataSerializer/n()/call l", """
                    // CraftBukkit start
                    if (itemstack.getTag() != null) {
                        // Paper start - Fix skulls of same owner - restore orig ID since we changed it on send to client
                        if (itemstack.tag.hasKey("SkullOwnerOrig")) {
                            NBTTagCompound owner = itemstack.tag.getCompound("SkullOwner");
                            if (itemstack.tag.hasKey("SkullOwnerOrig")) {
                                owner.map.put("Id", itemstack.tag.map.get("SkullOwnerOrig"));
                                itemstack.tag.remove("SkullOwnerOrig");
                            }
                        }
                        // Paper end
                        // CraftItemStack.setItemMeta(itemstack, CraftItemStack.getItemMeta(itemstack)); // Paper - This is no longer needed due to NBT being supported
                    }
                    // CraftBukkit end
        """);
        source.insert("before PacketDataSerializer/e(int)", """
            public String readUTF(int maxLength) { return this.e(maxLength); } // Paper - OBFHELPER
        """);
        source.insert("before PacketDataSerializer/a(String, int)", """
            public PacketDataSerializer writeUtf(final String string, final int maxLength) { return this.a(string, maxLength); } // Paper - OBFHELPER
        """);
    }
}
