package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CommandBlock/setPoweredAndUpdate(Level, BlockPos, CommandBlockEntity, boolean)/pos", """
            private void setPoweredAndUpdate(final Level level, final BlockPos pos, final CommandBlockEntity commandBlock, boolean isPowered) { // Paper - remove final from isPowered
        """);
        source.insert("before CommandBlock/setPoweredAndUpdate(Level, BlockPos, CommandBlockEntity, boolean)/call setPowered", """
                    // Paper start - Call BlockRedstoneEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, isPowered)) {
                        return;
                    }
                    // Paper end - Call BlockRedstoneEvent
        """);
        source.replace("CommandBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call getBlockEntity", """
                if (level.getBlockEntity(pos) instanceof CommandBlockEntity commandBlockEntity && (player.canUseGameMasterBlocks() || (player.isCreative() && player.getBukkitEntity().hasPermission("minecraft.commandblock")))) { // Paper - command block permission
        """);
    }
}
