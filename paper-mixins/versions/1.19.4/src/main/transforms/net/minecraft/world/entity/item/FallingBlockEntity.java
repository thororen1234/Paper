package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FallingBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FallingBlockEntity/call defineId", """
            public boolean autoExpire = true; // Paper - Auto expire setting
        """);
        source.insert("after FallingBlockEntity/tick()/modifiers", """
                // Paper start - fix sand duping
                if (this.isRemoved()) {
                    return;
                }
                // Paper end - fix sand duping
        """);
        source.insert("after FallingBlockEntity/tick()/call move", """

                    // Paper start - fix sand duping
                    if (this.isRemoved()) {
                        return;
                    }
                    // Paper end - fix sand duping

                    // Paper start - Configurable EntityFallingBlock height nerf
                    if (this.level.paperConfig().fixes.fallingBlockHeightNerf.test(v -> this.getY() > v)) {
                        if (this.dropItem && this.level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                            this.spawnAtLocation(block);
                        }

                        this.discard();
                        return;
                    }
                    // Paper end
        """);
        source.replace("FallingBlockEntity/tick()/call getY", """
                            if (!this.level.isClientSide && ((this.time > 100 && autoExpire) && (blockposition.getY() <= this.level.getMinBuildHeight() || blockposition.getY() > this.level.getMaxBuildHeight()) || (this.time > 600 && autoExpire))) { // Paper - Auto expire setting
        """);
        source.insert("after FallingBlockEntity/addAdditionalSaveData(CompoundTag)/if", """
                if (!autoExpire) {nbt.putBoolean("Paper.AutoExpire", false);} // Paper - AutoExpire setting
        """);
        source.replace("before FallingBlockEntity/readAdditionalSaveData(CompoundTag)/if [4/5]", "before FallingBlockEntity/readAdditionalSaveData(CompoundTag)/access blockData", """
                if (nbt.contains("TileEntityData", 10) && !(this.level.paperConfig().entities.spawning.filterBadTileEntityNbtFromFallingBlocks && this.blockState.getBlock() instanceof net.minecraft.world.level.block.GameMasterBlock)) {
        """);
        source.insert("tail FallingBlockEntity/readAdditionalSaveData(CompoundTag)", """
                // Paper start - Try and load origin location from the old NBT tags for backwards compatibility
                if (nbt.contains("SourceLoc_x")) {
                    int srcX = nbt.getInt("SourceLoc_x");
                    int srcY = nbt.getInt("SourceLoc_y");
                    int srcZ = nbt.getInt("SourceLoc_z");
                    this.setOrigin(new org.bukkit.Location(level.getWorld(), srcX, srcY, srcZ));
                }

                if (nbt.contains("Paper.AutoExpire")) {
                    this.autoExpire = nbt.getBoolean("Paper.AutoExpire");
                }
                // Paper end
        """);
    }
}
