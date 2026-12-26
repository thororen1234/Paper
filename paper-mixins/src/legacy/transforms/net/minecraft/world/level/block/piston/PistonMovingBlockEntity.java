package io.papermc.paper.transforms.net.minecraft.world.level.block.piston;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PistonMovingBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PistonMovingBlockEntity/moveCollidedEntities(Level, BlockPos, float, PistonMovingBlockEntity)/call setDeltaMovement", """
                                        // Paper - EAR items stuck in in slime pushed by a piston
                                        entity.activatedTick = Math.max(entity.activatedTick, net.minecraft.server.MinecraftServer.currentTick + 10);
                                        entity.activatedImmunityTick = Math.max(entity.activatedImmunityTick, net.minecraft.server.MinecraftServer.currentTick + 10);
                                        // Paper end
        """);
        source.replace("after PistonMovingBlockEntity/tick(Level, BlockPos, BlockState, PistonMovingBlockEntity)/call isAir", "before PistonMovingBlockEntity/tick(Level, BlockPos, BlockState, PistonMovingBlockEntity)/call updateOrDestroy",
        //? if >= 1.20.4 {
            """
                                world.setBlock(pos, blockEntity.movedState, io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPistonDuplication ? 84 : (84 | Block.UPDATE_CLIENTS)); // Paper - fix a variety of piston desync dupes; force notify (flag 2), it's possible the set type by the piston block (which doesn't notify) set this block to air
        """);
        //?} else if >= 1.19.4 {
        /*    """
                                world.setBlock(pos, blockEntity.movedState, io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPistonDuplication ? 84 : (84 | 2)); // Paper - force notify (flag 2), it's possible the set type by the piston block (which doesn't notify) set this block to air
        """);
        *///?} else {
        /*    """
                                world.setBlock(pos, blockEntity.movedState, com.destroystokyo.paper.PaperConfig.allowPistonDuplication ? 84 : (84 | 2)); // Paper - force notify (flag 2), it's possible the set type by the piston block (which doesn't notify) set this block to air
        """);
        *///?}
    }
}
