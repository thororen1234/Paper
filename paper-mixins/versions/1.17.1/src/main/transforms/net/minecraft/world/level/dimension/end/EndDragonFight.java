package io.papermc.paper.transforms.net.minecraft.world.level.dimension.end;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndDragonFight implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head EndDragonFight/<init>(ServerLevel, long, CompoundTag)", """
                // Paper start
                this.needsStateScanning = world.paperConfig.scanForLegacyEnderDragon;
                if (!this.needsStateScanning) this.dragonKilled = true;
                // Paper end
        """);
        source.replace("before EndDragonFight/scanState()/if [4/5]", "head EndDragonFight/scanState()/block [7/8]", """
                    if (!bl && this.level.paperConfig.shouldRemoveDragon) {
        """);
        source.replace("before EndDragonFight/setDragonKilled(EnderDragon)/logical_complement", "after EndDragonFight/setDragonKilled(EnderDragon)/call getHeightmapPos", """
                    // Paper start - DragonEggFormEvent
                    BlockPos eggPosition = this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, EndPodiumFeature.END_PODIUM_LOCATION);
                    org.bukkit.craftbukkit.block.CraftBlock eggBlock = org.bukkit.craftbukkit.block.CraftBlock.at(this.level, eggPosition);
                    org.bukkit.craftbukkit.block.CraftBlockState eggState = org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(this.level, eggPosition);
                    eggState.setData(Blocks.DRAGON_EGG.defaultBlockState());
                    io.papermc.paper.event.block.DragonEggFormEvent eggEvent = new io.papermc.paper.event.block.DragonEggFormEvent(eggBlock, eggState,
                            new org.bukkit.craftbukkit.boss.CraftDragonBattle(this));
                    // Paper end - DragonEggFormEvent
                    if (this.level.paperConfig.enderDragonsDeathAlwaysPlacesDragonEgg || !this.previouslyKilled) { // Paper - always place dragon egg
                        // Paper start - DragonEggFormEvent
                        //this.world.setTypeUpdate(this.world.getHighestBlockYAt(HeightMap.Type.MOTION_BLOCKING, WorldGenEndTrophy.a), Blocks.DRAGON_EGG.getBlockData());
                    } else {
                        eggEvent.setCancelled(true);
        """);
        source.insert("after EndDragonFight/setDragonKilled(EnderDragon)/if [2/2]", """
                    if (eggEvent.callEvent()) {
                        eggEvent.getNewState().update(true);
                    }
                    // Paper end - DragonEggFormEvent
        """);
        source.insert("before EndDragonFight/spawnExitPortal(boolean)/call place", """
                // Paper start - Prevent "softlocked" exit portal generation
                if (this.portalLocation.getY() <= this.level.getMinBuildHeight()) {
                    this.portalLocation = this.portalLocation.atY(this.level.getMinBuildHeight() + 1);
                }
                // Paper end

        """);
        source.insert("before EndDragonFight/createNewDragon()/return", """
                this.resetSpikeCrystals(); // Paper
        """);
    }
}
