package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntitySign implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TileEntitySign/i", """
            public static final int MAX_SIGN_LINE_LENGTH = Integer.getInteger("Paper.maxSignLength", 80); // Paper
            private static final boolean CONVERT_LEGACY_SIGNS = Boolean.getBoolean("convertLegacySigns");
            public java.util.UUID signEditor; // Paper
        """);
        source.insert("before TileEntitySign/save(NBTTagCompound)/call b", """
                // CraftBukkit start
                if (CONVERT_LEGACY_SIGNS) { // Paper
                    nbttagcompound.setBoolean("Bukkit.isConverted", true);
                }
                // CraftBukkit end

        """);
        source.replace("after TileEntitySign/load(NBTTagCompound)/call load", "head TileEntitySign/load(NBTTagCompound)/anonymous", """
                ICommandListener icommandlistener = new ISignCommandListener() { // Paper
        """);
        source.replace("head TileEntitySign/load(NBTTagCompound)/anonymous/C_()", "tail TileEntitySign/load(NBTTagCompound)/anonymous/C_()", """
                        return MinecraftServer.getServer(); // Paper - world may be null
        """);
        source.insert("before TileEntitySign/load(NBTTagCompound)/i", """
                // CraftBukkit start - Add an option to convert signs correctly
                // This is done with a flag instead of all the time because
                // we have no way to tell whether a sign is from 1.7.10 or 1.8

                boolean oldSign = Boolean.getBoolean("convertLegacySigns") && !nbttagcompound.getBoolean("Bukkit.isConverted");

        """);
        source.replace("after TileEntitySign/load(NBTTagCompound)/s", "after TileEntitySign/load(NBTTagCompound)/ichatbasecomponent", """
                    if (s != null && s.length() > 2048) {
                        s = "\\"\\"";
                    }
        """);
        source.replace("before TileEntitySign/load(NBTTagCompound)/type_cast", "tail TileEntitySign/load(NBTTagCompound)/block [4/4]", """
                        //IChatBaseComponent ichatbasecomponent = IChatBaseComponent.ChatSerializer.a(s); // Paper - move down - the old format might throw a json error

                        if (oldSign && !isLoadingStructure) { // Paper - saved structures will be in the new format, but will not have isConverted
                            lines[i] = org.bukkit.craftbukkit.util.CraftChatMessage.fromString(s)[0];
                            continue;
                        }
                        // CraftBukkit end
                        IChatBaseComponent ichatbasecomponent = IChatBaseComponent.ChatSerializer.a(s); // Paper - after old sign

                        try {
                            this.lines[i] = ChatComponentUtils.filterForDisplay(icommandlistener, ichatbasecomponent, (Entity) null);
                        } catch (CommandException commandexception) {
                            this.lines[i] = ichatbasecomponent;
                        }
                    } catch (com.google.gson.JsonParseException jsonparseexception) {
                        this.lines[i] = new ChatComponentText(s);
        """);
        source.replace("head TileEntitySign/a(EntityHuman)", "tail TileEntitySign/a(EntityHuman)", """
                // Paper start
                //this.h = entityhuman;
                signEditor = entityhuman != null ? entityhuman.getUniqueID() : null;
                // Paper end
        """);
        source.replace("head TileEntitySign/b(EntityHuman)", "head TileEntitySign/b(EntityHuman)/anonymous", """
                ICommandListener icommandlistener = new ISignCommandListener() { // Paper
        """);
        source.replace("TileEntitySign/b(EntityHuman)/call b", """
                            // CraftBukkit start
                            // entityhuman.C_().getCommandHandler().a(icommandlistener, chatclickable.b());
                            CommandBlockListenerAbstract.executeSafely(icommandlistener, new org.bukkit.craftbukkit.command.ProxiedNativeCommandSender(
                                    icommandlistener,
                                    new org.bukkit.craftbukkit.command.CraftBlockCommandSender(icommandlistener),
                                    entityhuman.getBukkitEntity()
                            ), chatclickable.b());
                            // CraftBukkit end
        """);
        source.insert("tail TileEntitySign", """
            public interface ISignCommandListener extends ICommandListener {} // Paper
        """);
    }
}
