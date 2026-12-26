package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketDataSerializer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access UUID", """

        import org.bukkit.craftbukkit.inventory.CraftItemStack; // CraftBukkit
        """);
        source.insert("before PacketDataSerializer/a()", """
            // Paper start
        """);
        source.replace("head PacketDataSerializer/a()", "after PacketDataSerializer/a()/abyte", """
                return readByteArray(Short.MAX_VALUE);
            }

            public byte[]readByteArray(int limit) {
                int len = this.e();
                if (len > limit) throw new DecoderException("The received a byte array longer than allowed " + len + " > " + limit);
                byte[] abyte = new byte[len];
            // Paper end
        """);
        source.replace("head PacketDataSerializer/a(Class<T>)", "tail PacketDataSerializer/a(Class<T>)", """
                return ((T[]) oclass.getEnumConstants())[this.e()]; // CraftBukkit - fix decompile error
        """);
        source.replace("after PacketDataSerializer/a(NBTTagCompound)/call a", "before PacketDataSerializer/a(NBTTagCompound)/throw", """
                    } catch (Exception ioexception) { // CraftBukkit - IOException -> Exception
        """);
        source.replace("head PacketDataSerializer/a(ItemStack)", "after PacketDataSerializer/a(ItemStack)/equal_to", """
                if (itemstack == null || itemstack.getItem() == null) { // CraftBukkit - NPE fix itemstack.getItem()
        """);
        source.insert("after PacketDataSerializer/a(ItemStack)/call p", """
                        // Spigot start - filter
                        itemstack = itemstack.cloneItemStack();
                        CraftItemStack.setItemMeta(itemstack, CraftItemStack.getItemMeta(itemstack));
                        // Spigot end
        """);
        source.insert("after PacketDataSerializer/i()/call h", """
                    // CraftBukkit start
                    if (itemstack.getTag() != null) {
                        CraftItemStack.setItemMeta(itemstack, CraftItemStack.getItemMeta(itemstack));
                    }
                    // CraftBukkit end
        """);
        source.replace("after PacketDataSerializer/release(int)", "tail PacketDataSerializer", "");
    }
}
