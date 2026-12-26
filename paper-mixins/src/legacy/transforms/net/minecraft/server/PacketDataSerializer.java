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
        //? if >= 1.11.2 {
        source.replace("head PacketDataSerializer/a(ItemStack)", "after PacketDataSerializer/a(ItemStack)/call isEmpty", """
                if (itemstack.isEmpty() || itemstack.getItem() == null) { // CraftBukkit - NPE fix itemstack.getItem()
        """);
        source.insert("after PacketDataSerializer/a(ItemStack)/call q",
        //?} else {
        /*source.replace("head PacketDataSerializer/a(ItemStack)", "after PacketDataSerializer/a(ItemStack)/equal_to", """
                if (itemstack == null || itemstack.getItem() == null) { // CraftBukkit - NPE fix itemstack.getItem()
        """);
        source.insert("after PacketDataSerializer/a(ItemStack)/call p",
        *///?}
            """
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
        //? if >= 1.10.2 {
        source.replace("before PacketDataSerializer/a(String)/if", "after PacketDataSerializer/a(String)/plus", """
                if (abyte.length > 44767) { // Paper - raise limit a bit more as normal means can trigger this
                    throw new EncoderException("String too big (was " + s.length() + " bytes encoded, max " + 44767 + ")"); // Paper
        """);
        //?}
    }
}
