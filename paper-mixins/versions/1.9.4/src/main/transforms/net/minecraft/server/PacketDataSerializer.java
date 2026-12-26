package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketDataSerializer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.craftbukkit.inventory.CraftItemStack; // CraftBukkit
        """);
        source.replace("head PacketDataSerializer/a(Class<T>)", "tail PacketDataSerializer/a(Class<T>)", """
                return ((T[]) oclass.getEnumConstants())[this.g()]; // CraftBukkit - fix decompile error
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
        source.insert("after PacketDataSerializer/k()/call j", """
                    // CraftBukkit start
                    if (itemstack.getTag() != null) {
                        CraftItemStack.setItemMeta(itemstack, CraftItemStack.getItemMeta(itemstack));
                    }
                    // CraftBukkit end
        """);
    }
}
