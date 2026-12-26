package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FallingBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FallingBlockEntity/access class", """
            public boolean autoExpire = true; // Paper - Expand FallingBlock API
        """);
        source.insert("before FallingBlockEntity/tick()/call handlePortal", """
                    // Paper start - Configurable falling blocks height nerf
                    if (this.level().paperConfig().fixes.fallingBlockHeightNerf.test(v -> this.getY() > v)) {
                        if (this.dropItem && this.level() instanceof final ServerLevel serverLevel && serverLevel.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                            this.spawnAtLocation(serverLevel, block);
                        }

                        this.discard(EntityRemoveEvent.Cause.OUT_OF_WORLD);
                        return;
                    }
                    // Paper end - Configurable falling blocks height nerf
        """);
        source.replace("FallingBlockEntity/tick()/call getY", """
                                if ((this.time > 100 && autoExpire) && (blockposition.getY() <= this.level().getMinY() || blockposition.getY() > this.level().getMaxY()) || (this.time > 600 && autoExpire)) { // Paper - Expand FallingBlock API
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
        source.replace("FallingBlockEntity/teleport(TeleportTransition)/use flag", """
                this.forceTickAfterTeleportToDuplicate = entity != null && flag && io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowUnsafeEndPortalTeleportation; // Paper
        """);
    }
}
