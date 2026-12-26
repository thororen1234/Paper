package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CommandBlock/setPoweredAndUpdate(Level, BlockPos, CommandBlockEntity, boolean)/not_equal_to", """
                // CraftBukkit start
                org.bukkit.block.Block bukkitBlock = level.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ());
                int old = isPowered ? 15 : 0;
                int current = powered ? 15 : 0;

                org.bukkit.event.block.BlockRedstoneEvent eventRedstone = new org.bukkit.event.block.BlockRedstoneEvent(bukkitBlock, old, current);
                level.getCraftServer().getPluginManager().callEvent(eventRedstone);
                powered = eventRedstone.getNewCurrent() > 0;
                // CraftBukkit end
        """);
        source.replace("before CommandBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/if", "after CommandBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/instance_of", """
                if (blockEntity instanceof CommandBlockEntity && (player.canUseGameMasterBlocks() || (player.isCreative() && player.getBukkitEntity().hasPermission("minecraft.commandblock")))) { // Paper - command block permission
        """);
    }
}
