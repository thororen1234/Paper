package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FallingBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FallingBlockEntity/tick()/modifiers", """
                // Paper start - fix sand duping
                if (this.isRemoved()) {
                    return;
                }
                // Paper end - fix sand duping
        """);
        source.replace("before FallingBlockEntity/tick()/call defaultBlockState", "after FallingBlockEntity/tick()/call removeBlock", """
                        // Paper start - fix cancelling block falling causing client desync
                        if (this.level.getBlockState(blockposition).is(block)) {
                            if (CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, Blocks.AIR.defaultBlockState()).isCancelled()) {
                                if (this.level.getBlockState(blockposition).is(block)) { //if listener didn't update the block
                                    ((ServerLevel) level).getChunkSource().blockChanged(blockposition);
                                }
                                this.discard();
                                return;
                            } else {
                                this.level.removeBlock(blockposition, false);
                            }
                            // Paper end - fix cancelling block falling causing client desync
        """);
        source.insert("after FallingBlockEntity/tick()/call move", """

                    // Paper start - fix sand duping
                    if (this.isRemoved()) {
                        return;
                    }
                    // Paper end - fix sand duping

                    // Paper start - Configurable EntityFallingBlock height nerf
                    if (this.level.paperConfig.fallingBlockHeightNerf != 0 && this.getY() > this.level.paperConfig.fallingBlockHeightNerf) {
                        if (this.dropItem && this.level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                            this.spawnAtLocation(block);
                        }

                        this.discard();
                        return;
                    }
                    // Paper end
        """);
        source.insert("after FallingBlockEntity/readAdditionalSaveData(CompoundTag)/call readBlockState", """
                // Paper start - Block FallingBlocks with Command Blocks
                final Block b = this.blockState.getBlock();
                if (this.level.paperConfig.filterNBTFromSpawnEgg
                    && (b == Blocks.COMMAND_BLOCK
                    || b == Blocks.REPEATING_COMMAND_BLOCK
                    || b == Blocks.CHAIN_COMMAND_BLOCK
                    || b == Blocks.JIGSAW
                    || b == Blocks.STRUCTURE_BLOCK
                    || b instanceof net.minecraft.world.level.block.GameMasterBlock)) {
                    this.blockState = Blocks.STONE.defaultBlockState();
                }
                // Paper end
        """);
        source.insert("tail FallingBlockEntity/readAdditionalSaveData(CompoundTag)", """
                // Paper start - Try and load origin location from the old NBT tags for backwards compatibility
                if (nbt.contains("SourceLoc_x")) {
                    int srcX = nbt.getInt("SourceLoc_x");
                    int srcY = nbt.getInt("SourceLoc_y");
                    int srcZ = nbt.getInt("SourceLoc_z");
                    this.setOrigin(new org.bukkit.Location(level.getWorld(), srcX, srcY, srcZ));
                }
                // Paper end
        """);
    }
}
