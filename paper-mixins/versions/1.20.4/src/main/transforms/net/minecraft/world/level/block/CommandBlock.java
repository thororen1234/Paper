package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CommandBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/if", "before CommandBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/type_cast", """
                if (tileentity instanceof CommandBlockEntity && (player.canUseGameMasterBlocks() || (player.isCreative() && player.getBukkitEntity().hasPermission("minecraft.commandblock")))) { // Paper - command block permission
        """);
    }
}
