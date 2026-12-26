package io.papermc.paper.transforms.net.minecraft.world.level.block.piston;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PistonMovingBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PistonMovingBlockEntity/direction", "    private Direction direction = Direction.DOWN; // Paper - default to first value to avoid NPE\n");
        source.insert("after PistonMovingBlockEntity/moveCollidedEntities(Level, BlockPos, float, PistonMovingBlockEntity)/call setDeltaMovement", """
                                    // Paper - EAR items stuck in slime pushed by a piston
                                    entity.activatedTick = Math.max(entity.activatedTick, net.minecraft.server.MinecraftServer.currentTick + 10);
                                    entity.activatedImmunityTick = Math.max(entity.activatedImmunityTick, net.minecraft.server.MinecraftServer.currentTick + 10);
                                    // Paper end
        """);
        source.replace("PistonMovingBlockEntity/tick(Level, BlockPos, BlockState, PistonMovingBlockEntity)/access UPDATE_NONE", """
                                level.setBlock(pos, entity.movedState, Block.UPDATE_NONE | Block.UPDATE_MOVE_BY_PISTON | Block.UPDATE_KNOWN_SHAPE | (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPistonDuplication ? 0 : Block.UPDATE_CLIENTS)); // Paper - fix a variety of piston desync dupes; force notify (flag 2), it's possible the set type by the piston block (which doesn't notify) set this block to air
        """);
    }
}
