package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FallingBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FallingBlockEntity/call defineId", """
            public boolean autoExpire = true; // Paper - Expand FallingBlock API
        """);
        source.insert("after FallingBlockEntity/tick()/call move", """
                    // Paper start - Configurable falling blocks height nerf
                    if (this.level().paperConfig().fixes.fallingBlockHeightNerf.test(v -> this.getY() > v)) {
                        if (this.dropItem && this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                            this.spawnAtLocation(block);
                        }

                        this.discard(EntityRemoveEvent.Cause.OUT_OF_WORLD);
                        return;
                    }
                    // Paper end - Configurable falling blocks height nerf
        """);
        source.replace("FallingBlockEntity/tick()/call getY", """
                            if (!this.level().isClientSide && ((this.time > 100 && autoExpire) && (blockposition.getY() <= this.level().getMinBuildHeight() || blockposition.getY() > this.level().getMaxBuildHeight()) || (this.time > 600 && autoExpire))) { // Paper - Expand FallingBlock API
        """);
        source.insert("tail FallingBlockEntity/addAdditionalSaveData(CompoundTag)", """
                if (!autoExpire) {nbt.putBoolean("Paper.AutoExpire", false);} // Paper - Expand FallingBlock API
        """);
        source.replace("before FallingBlockEntity/readAdditionalSaveData(CompoundTag)/if [4/5]", "before FallingBlockEntity/readAdditionalSaveData(CompoundTag)/call copy", """
                if (nbt.contains("TileEntityData", 10) && !(this.level().paperConfig().entities.spawning.filterBadTileEntityNbtFromFallingBlocks && this.blockState.getBlock() instanceof net.minecraft.world.level.block.GameMasterBlock)) { // Paper - Filter bad block entity nbt data from falling blocks
        """);
        source.insert("tail FallingBlockEntity/readAdditionalSaveData(CompoundTag)", """
                // Paper start - Expand FallingBlock API
                 if (nbt.contains("Paper.AutoExpire")) {
                    this.autoExpire = nbt.getBoolean("Paper.AutoExpire");
                 }
                // Paper end - Expand FallingBlock API
        """);
        //? if >= 1.21.1 {
        source.replace("before FallingBlockEntity/changeDimension(DimensionTransition)/assignment", "before FallingBlockEntity/changeDimension(DimensionTransition)/return", """
                this.forceTickAfterTeleportToDuplicate = entity != null && flag && io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowUnsafeEndPortalTeleportation; // Paper
        """);
        //?}
    }
}
