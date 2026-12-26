package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandBlockListenerAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import org.bukkit.command.CommandSender;
        """);
        source.insert("after CommandBlockListenerAbstract/customName", """
            // CraftBukkit start
            @Override
            public abstract CommandSender getBukkitSender(CommandListenerWrapper wrapper);
            // CraftBukkit end
        """);
        source.replace("CommandBlockListenerAbstract/b(NBTTagCompound)/access customName", """
                    this.customName = MCUtil.getBaseComponentFromNbt("CustomName", nbttagcompound); // Paper - Catch ParseException
        """);
        source.replace("before CommandBlockListenerAbstract/a(World)/i", "before CommandBlockListenerAbstract/a(World)/catch", """
                                this.successCount = minecraftserver.getCommandDispatcher().dispatchServerCommand(this.getWrapper(), this.command); // CraftBukkit
        """);
        source.insert("head CommandBlockListenerAbstract/setName(IChatBaseComponent)", """
                // CraftBukkit start
                if (ichatbasecomponent == null) {
                    ichatbasecomponent = new ChatComponentText("@");
                }
                // CraftBukkit end
        """);
    }
}
