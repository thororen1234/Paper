package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntitySign implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TileEntitySign/b(NBTTagCompound)/for_loop", """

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
        source.insert("after TileEntitySign/a(NBTTagCompound)/s", """
                    if (s != null && s.length() > 2048) {
                        s = "\\"\\"";
                    }
        """);
        source.insert("after TileEntitySign/a(NBTTagCompound)/ichatbasecomponent", """

                        if (oldSign) {
                            lines[i] = org.bukkit.craftbukkit.util.CraftChatMessage.fromString(s)[0];
                            continue;
                        }
                        // CraftBukkit end
        """);
        source.replace("TileEntitySign/b(EntityHuman)/call b", """
                            // CraftBukkit start
                            // MinecraftServer.getServer().getCommandHandler().a(tileentitysignplayerwrapper, chatclickable.b());
                            CommandBlockListenerAbstract.executeCommand(entityhuman, (org.bukkit.entity.Player) entityhuman.getBukkitEntity(), chatclickable.b());
                            // CraftBukkit end
        """);
    }
}
