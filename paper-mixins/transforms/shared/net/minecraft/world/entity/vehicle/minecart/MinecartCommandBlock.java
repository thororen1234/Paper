package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle.minecart;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecartCommandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MinecartCommandBlock/interact(Player, InteractionHand, Vec3)/call canUseGameMasterBlocks", """
                if (!player.canUseGameMasterBlocks() && (!player.isCreative() || !player.getBukkitEntity().hasPermission("minecraft.commandblock"))) { // Paper - command block permission
        """);
        source.replace("MinecartCommandBlock/MinecartCommandBase/createCommandSourceStack(ServerLevel, CommandSource)/access GAMEMASTER", """
                        LevelBasedPermissionSet.forLevel(net.minecraft.server.permissions.PermissionLevel.byId(level.paperConfig().commandBlocks.permissionsLevel)), // Paper - configurable command block perm level
        """);
        source.insert("after MinecartCommandBlock/MinecartCommandBase/isValid()", """

                // CraftBukkit start
                @Override
                public org.bukkit.command.CommandSender getBukkitSender(CommandSourceStack wrapper) {
                    return MinecartCommandBlock.this.getBukkitEntity();
                }

                @Override
                public ServerLevel getLevel() {
                    return (ServerLevel) MinecartCommandBlock.this.level();
                }
                // CraftBukkit end
        """);
    }
}
