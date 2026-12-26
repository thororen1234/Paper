package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "before CommandBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/if", "after CommandBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/instance_of",
            //?} else if >= 1.20.6 {
            /*"before CommandBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/if", "before CommandBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/type_cast",
            *///?} else {
            /*"before CommandBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/if", "before CommandBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/type_cast",
            *///?}
            """
                if (tileentity instanceof CommandBlockEntity && (player.canUseGameMasterBlocks() || (player.isCreative() && player.getBukkitEntity().hasPermission("minecraft.commandblock")))) { // Paper - command block permission
        """);
    }
}
