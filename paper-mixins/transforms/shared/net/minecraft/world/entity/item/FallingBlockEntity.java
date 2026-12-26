package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FallingBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FallingBlockEntity/call defineId", "    public boolean autoExpire = true; // Paper - Expand FallingBlock API\n");
        source.insert("before FallingBlockEntity/fall(Level, BlockPos, BlockState)/call getFluidState", """
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, state.getFluidState().createLegacyBlock())) return entity; // CraftBukkit
        """);
        source.replace("FallingBlockEntity/tick()/call discard [1/6]", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before FallingBlockEntity/tick()/call handlePortal", """
                    // Paper start - Configurable falling blocks height nerf
                    if (this.level().paperConfig().fixes.fallingBlockHeightNerf.test(v -> this.getY() > v)) {
                        if (this.dropItem && this.level() instanceof final ServerLevel serverLevel && serverLevel.getGameRules().get(GameRules.ENTITY_DROPS)) {
                            this.spawnAtLocation(serverLevel, block);
                        }
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.OUT_OF_WORLD);
                        return;
                    }
                    // Paper end - Configurable falling blocks height nerf
        """);
        source.replace("FallingBlockEntity/tick()/call getY", """
                            if ((this.time > 100 && this.autoExpire) && (pos.getY() <= this.level().getMinY() || pos.getY() > this.level().getMaxY()) || (this.time > 600 && this.autoExpire)) { // Paper - Expand FallingBlock API
        """);
        source.replace("FallingBlockEntity/tick()/call discard [2/6]", """
                                this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DROP); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before FallingBlockEntity/tick()/call setBlockAndUpdate", """
                                        // CraftBukkit start
                                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this, pos, this.blockState)) {
                                            this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // SPIGOT-6586 called before the event in previous versions
                                            return;
                                        }
                                        // CraftBukkit end
        """);
        source.replace("FallingBlockEntity/tick()/call discard [3/6]", """
                                            this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("FallingBlockEntity/tick()/call discard [4/6]", """
                                            this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DROP); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("FallingBlockEntity/tick()/call discard [5/6]", """
                                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DROP); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("FallingBlockEntity/tick()/call discard [6/6]", """
                                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("after FallingBlockEntity/addAdditionalSaveData(ValueOutput)/access cancelDrop", """
                if (!this.autoExpire) output.putBoolean("Paper.AutoExpire", false); // Paper - Expand FallingBlock API
        """);
        source.replace("FallingBlockEntity/readAdditionalSaveData(ValueInput)/use CompoundTag", """
                this.blockData = input.read("TileEntityData", CompoundTag.CODEC).map(blockData -> this.level().paperConfig().entities.spawning.filterBadTileEntityNbtFromFallingBlocks && this.blockState.getBlock() instanceof net.minecraft.world.level.block.GameMasterBlock ? null : blockData).map(CompoundTag::copy).orElse(null); // Paper - Filter bad block entity nbt data from falling blocks
        """);
        source.insert("after FallingBlockEntity/readAdditionalSaveData(ValueInput)/access cancelDrop", """
                this.autoExpire = input.getBooleanOr("Paper.AutoExpire", true); // Paper - Expand FallingBlock API
        """);
        source.replace("FallingBlockEntity/teleport(TeleportTransition)/use fromOrToEnd", """
                this.forceTickAfterTeleportToDuplicate = newEntity != null && fromOrToEnd && io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowUnsafeEndPortalTeleportation; // Paper
        """);
    }
}
