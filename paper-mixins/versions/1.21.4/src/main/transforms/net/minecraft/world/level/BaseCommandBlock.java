package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseCommandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BaseCommandBlock/customName", """
            // CraftBukkit start
            @Override
            public abstract org.bukkit.command.CommandSender getBukkitSender(CommandSourceStack wrapper);
            // CraftBukkit end

        """);
        source.replace("BaseCommandBlock/performCommand(Level)/call getCommands", """
                            server.getCommands().dispatchServerCommand(commandSourceStack, this.command); // CraftBukkit
        """);
        source.insert("before BaseCommandBlock/sendSystemMessage(Component)/plus", """
                    org.spigotmc.AsyncCatcher.catchOp("sendSystemMessage to a command block"); // Paper - Don't broadcast messages to command blocks
        """);
        source.replace("head BaseCommandBlock/usedBy(Player)", "after BaseCommandBlock/usedBy(Player)/logical_complement", """
                if (!player.canUseGameMasterBlocks() && (!player.isCreative() || !player.getBukkitEntity().hasPermission("minecraft.commandblock"))) { // Paper - command block permission
        """);
    }
}
