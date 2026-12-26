package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FallingBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before FallingBlockEntity", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityRemoveEvent;
        // CraftBukkit end

        """);
        source.insert("after FallingBlockEntity/access class", """
            public boolean autoExpire = true; // Paper - Expand FallingBlock API
        """);
        source.insert("before FallingBlockEntity/fall(Level, BlockPos, BlockState)/int_literal", """
                if (!CraftEventFactory.callEntityChangeBlockEvent(fallingBlockEntity, pos, blockState.getFluidState().createLegacyBlock())) return fallingBlockEntity; // CraftBukkit
        """);
        source.replace("after FallingBlockEntity/tick()/call isAir", "tail FallingBlockEntity/tick()/block [2/25]", """
                    this.discard(EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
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
                            if ((this.time > 100 && autoExpire) && (blockPos.getY() <= this.level().getMinY() || blockPos.getY() > this.level().getMaxY()) || (this.time > 600 && autoExpire)) { // Paper - Expand FallingBlock API
        """);
        source.replace("before FallingBlockEntity/tick()/use this [21/52]", "tail FallingBlockEntity/tick()/block [8/25]", """
                                this.discard(EntityRemoveEvent.Cause.DROP); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before FallingBlockEntity/tick()/call setBlock", """
                                        // CraftBukkit start
                                        if (!CraftEventFactory.callEntityChangeBlockEvent(this, blockPos, this.blockState)) {
                                            this.discard(EntityRemoveEvent.Cause.DESPAWN); // SPIGOT-6586 called before the event in previous versions
                                            return;
                                        }
                                        // CraftBukkit end
        """);
        source.replace("after FallingBlockEntity/tick()/call broadcast", "after FallingBlockEntity/tick()/use this [34/52]", """
                                            this.discard(EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("head FallingBlockEntity/tick()/block [22/25]", "after FallingBlockEntity/tick()/use this [43/52]", """
                                            this.discard(EntityRemoveEvent.Cause.DROP); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("head FallingBlockEntity/tick()/block [23/25]", "after FallingBlockEntity/tick()/use this [46/52]", """
                                        this.discard(EntityRemoveEvent.Cause.DROP); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("head FallingBlockEntity/tick()/block [25/25]", "after FallingBlockEntity/tick()/use this [50/52]", """
                                    this.discard(EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("tail FallingBlockEntity/addAdditionalSaveData(CompoundTag)", """
                if (!this.autoExpire) compound.putBoolean("Paper.AutoExpire", false); // Paper - Expand FallingBlock API
        """);
        source.replace("before FallingBlockEntity/readAdditionalSaveData(CompoundTag)/if [4/5]", "before FallingBlockEntity/readAdditionalSaveData(CompoundTag)/call copy", """
                if (compound.contains("TileEntityData", 10) && !(this.level().paperConfig().entities.spawning.filterBadTileEntityNbtFromFallingBlocks && this.blockState.getBlock() instanceof net.minecraft.world.level.block.GameMasterBlock)) { // Paper - Filter bad block entity nbt data from falling blocks
        """);
        source.insert("tail FallingBlockEntity/readAdditionalSaveData(CompoundTag)", """

                // Paper start - Expand FallingBlock API
                if (compound.contains("Paper.AutoExpire")) {
                    this.autoExpire = compound.getBoolean("Paper.AutoExpire");
                }
                // Paper end - Expand FallingBlock API
        """);
        source.replace("FallingBlockEntity/teleport(TeleportTransition)/use flag", """
                this.forceTickAfterTeleportToDuplicate = entity != null && flag && io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowUnsafeEndPortalTeleportation; // Paper
        """);
    }
}
