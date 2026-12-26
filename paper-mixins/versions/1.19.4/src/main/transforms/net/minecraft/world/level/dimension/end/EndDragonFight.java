package io.papermc.paper.transforms.net.minecraft.world.level.dimension.end;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndDragonFight implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EndDragonFight/call and", "before EndDragonFight/level", """
            private static final Component DEFAULT_BOSS_EVENT_NAME = Component.translatable("entity.minecraft.ender_dragon"); // Paper
            public final ServerBossEvent dragonEvent = (ServerBossEvent)(new ServerBossEvent(DEFAULT_BOSS_EVENT_NAME, BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.PROGRESS)).setPlayBossMusic(true).setCreateWorldFog(true); // Paper
        """);
        source.insert("head EndDragonFight/<init>(ServerLevel, long, CompoundTag)", """
                // Paper start
                this.needsStateScanning = world.paperConfig().entities.spawning.scanForLegacyEnderDragon;
                if (!this.needsStateScanning) this.dragonKilled = true;
                // Paper end
        """);
        source.replace("after EndDragonFight/<init>(ServerLevel, long, CompoundTag)/if [5/6]", "tail EndDragonFight/<init>(ServerLevel, long, CompoundTag)/block [7/10]", """
                    // Paper start - Killed statuses should be false for newly created worlds
                    // } else {
                    //     this.dragonKilled = true;
                    //     this.previouslyKilled = true;
                    // Paper end
        """);
        source.replace("before EndDragonFight/scanState()/if [4/5]", "head EndDragonFight/scanState()/block [7/8]", """
                    if (!bl && this.level.paperConfig().entities.behavior.shouldRemoveDragon) {
        """);
        source.replace("before EndDragonFight/setDragonKilled(EnderDragon)/logical_complement", "after EndDragonFight/setDragonKilled(EnderDragon)/call getHeightmapPos", """
                    // Paper start - DragonEggFormEvent
                    BlockPos eggPosition = this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, EndPodiumFeature.END_PODIUM_LOCATION);
                    org.bukkit.craftbukkit.block.CraftBlockState eggState = org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(this.level, eggPosition);
                    eggState.setData(Blocks.DRAGON_EGG.defaultBlockState());
                    io.papermc.paper.event.block.DragonEggFormEvent eggEvent = new io.papermc.paper.event.block.DragonEggFormEvent(org.bukkit.craftbukkit.block.CraftBlock.at(this.level, eggPosition), eggState,
                        new org.bukkit.craftbukkit.boss.CraftDragonBattle(this));
                    // Paper end - DragonEggFormEvent
                    if (this.level.paperConfig().entities.behavior.enderDragonsDeathAlwaysPlacesDragonEgg || !this.previouslyKilled) { // Paper - always place dragon egg
                        // Paper start - DragonEggFormEvent
                        //this.level.setBlockAndUpdate(this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, EndPodiumFeature.END_PODIUM_LOCATION), Blocks.DRAGON_EGG.defaultBlockState());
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
        source.insert("after EndDragonFight/createNewDragon()/assignment", """
                    this.resetSpikeCrystals(); // Paper
        """);
        source.insert("after EndDragonFight/updateDragon(EnderDragon)/call setName", """
                        // Paper start - reset to default name
                    } else {
                        this.dragonEvent.setName(DEFAULT_BOSS_EVENT_NAME);
                        // Paper end
        """);
    }
}
