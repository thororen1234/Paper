package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandBlockListenerAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access MinecraftServer", """
        import net.minecraft.server.MCUtil;
        """);
        source.insert("after CommandBlockListenerAbstract/customName", """
            // CraftBukkit start
            @Override
            public abstract org.bukkit.command.CommandSender getBukkitSender(CommandListenerWrapper wrapper);
            // CraftBukkit end
        """);
        source.replace("CommandBlockListenerAbstract/b(NBTTagCompound)/call setName", """
                    this.setName(MCUtil.getBaseComponentFromNbt("CustomName", nbttagcompound)); // Paper - Catch ParseException
        """);
        source.replace("before CommandBlockListenerAbstract/a(World)/call getCommandDispatcher", "before CommandBlockListenerAbstract/a(World)/catch", """
                                minecraftserver.getCommandDispatcher().dispatchServerCommand(commandlistenerwrapper, this.command); // CraftBukkit
        """);
        source.replace("head CommandBlockListenerAbstract/a(EntityHuman)", "after CommandBlockListenerAbstract/a(EntityHuman)/logical_complement", """
                if (!entityhuman.isCreativeAndOp() && !entityhuman.isCreative() && !entityhuman.getBukkitEntity().hasPermission("minecraft.commandblock")) { // Paper - command block permission
        """);
    }
}
