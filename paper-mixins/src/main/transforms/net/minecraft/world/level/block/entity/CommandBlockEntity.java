package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CommandBlockEntity/anonymous/setCommand(String)", """
                // CraftBukkit start
                @Override
                public org.bukkit.command.CommandSender getBukkitSender(CommandSourceStack wrapper) {
                    return new org.bukkit.craftbukkit.command.CraftBlockCommandSender(wrapper, CommandBlockEntity.this);
                }

                @Override
                public ServerLevel getLevel() {
                    return (ServerLevel) CommandBlockEntity.this.getLevel();
                }
                // CraftBukkit end

        """);
        source.replace("CommandBlockEntity/anonymous/createCommandSourceStack(ServerLevel, CommandSource)/access GAMEMASTER", """
                        LevelBasedPermissionSet.forLevel(net.minecraft.server.permissions.PermissionLevel.byId(level.paperConfig().commandBlocks.permissionsLevel)), // Paper - configurable command block perm level
        """);
    }
}
