package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntitySign implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TileEntitySign/save(NBTTagCompound)/for_loop", """

                // CraftBukkit start
                if (Boolean.getBoolean("convertLegacySigns")) {
                    nbttagcompound.setBoolean("Bukkit.isConverted", true);
                }
                // CraftBukkit end
        """);
        source.insert("before TileEntitySign/a(NBTTagCompound)/i", """
                // CraftBukkit start - Add an option to convert signs correctly
                // This is done with a flag instead of all the time because
                // we have no way to tell whether a sign is from 1.7.10 or 1.8

                boolean oldSign = Boolean.getBoolean("convertLegacySigns") && !nbttagcompound.getBoolean("Bukkit.isConverted");

        """);
        source.replace("after TileEntitySign/a(NBTTagCompound)/s", "after TileEntitySign/a(NBTTagCompound)/ichatbasecomponent", """
                    if (s != null && s.length() > 2048) {
                        s = "\\"\\"";
                    }
        """);
        source.replace("before TileEntitySign/a(NBTTagCompound)/type_cast", "tail TileEntitySign/a(NBTTagCompound)/block [4/4]", """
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
        source.replace("TileEntitySign/b(EntityHuman)/call b",
        //? if >= 1.11.2 {
            """
                            // CraftBukkit start
                            // entityhuman.B_().getCommandHandler().a(icommandlistener, chatclickable.b());
                            CommandBlockListenerAbstract.executeSafely(icommandlistener, new org.bukkit.craftbukkit.command.ProxiedNativeCommandSender(
                                    icommandlistener,
                                    new org.bukkit.craftbukkit.command.CraftBlockCommandSender(icommandlistener),
                                    entityhuman.getBukkitEntity()
                            ), chatclickable.b());
                            // CraftBukkit end
        """);
        //?} else {
        /*    """
                            // CraftBukkit start
                            // entityhuman.h().getCommandHandler().a(icommandlistener, chatclickable.b());
                            CommandBlockListenerAbstract.executeCommand(icommandlistener, new org.bukkit.craftbukkit.command.ProxiedNativeCommandSender(
                                    icommandlistener,
                                    new org.bukkit.craftbukkit.command.CraftBlockCommandSender(icommandlistener),
                                    entityhuman.getBukkitEntity()
                            ), chatclickable.b());
                            // CraftBukkit end
        """);
        *///?}
    }
}
