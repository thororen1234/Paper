package io.papermc.paper.transforms.net.minecraft.world.level.dimension.end;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndDragonFight implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EndDragonFight/validPlayer", """
            private static final Component DEFAULT_BOSS_EVENT_NAME = Component.translatable("entity.minecraft.ender_dragon"); // Paper - ensure reset EnderDragon boss event name
        """);
        source.replace("head EndDragonFight/<init>(ServerLevel, long, EndDragonFight.Data, BlockPos)", "after EndDragonFight/<init>(ServerLevel, long, EndDragonFight.Data, BlockPos)/call translatable", """
                this.dragonEvent = (ServerBossEvent) (new ServerBossEvent(DEFAULT_BOSS_EVENT_NAME, BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.PROGRESS)).setPlayBossMusic(true).setCreateWorldFog(true); // Paper - ensure reset EnderDragon boss event name
        """);
        //? if >= 1.21.1 {
        source.insert("after EndDragonFight/<init>(ServerLevel, long, EndDragonFight.Data, BlockPos)/if", """
                // Paper start - Add config to disable ender dragon legacy check
                if (data == EndDragonFight.Data.DEFAULT && !world.paperConfig().entities.spawning.scanForLegacyEnderDragon) {
                    this.needsStateScanning = false;
                    this.dragonKilled = true;
                }
                // Paper end - Add config to disable ender dragon legacy check
        """);
        //?} else {
        /*source.insert("before EndDragonFight/<init>(ServerLevel, long, EndDragonFight.Data, BlockPos)/use world", """
                // Paper start - Add config to disable ender dragon legacy check
                this.needsStateScanning = world.paperConfig().entities.spawning.scanForLegacyEnderDragon;
                if (!this.needsStateScanning) this.dragonKilled = true;
                // Paper end - Add config to disable ender dragon legacy check
        """);
        *///?}
        source.replace("before EndDragonFight/scanState()/if [4/5]", "head EndDragonFight/scanState()/block [7/8]", """
                    if (!flag && this.level.paperConfig().entities.behavior.shouldRemoveDragon) { // Paper - Toggle for removing existing dragon
        """);
        source.replace("before EndDragonFight/setDragonKilled(EnderDragon)/logical_complement", "after EndDragonFight/setDragonKilled(EnderDragon)/call getLocation", """
                    // Paper start - Add DragonEggFormEvent
                    BlockPos eggPosition = this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, EndPodiumFeature.getLocation(this.origin));
                    org.bukkit.craftbukkit.block.CraftBlockState eggState = org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(this.level, eggPosition);
                    eggState.setData(Blocks.DRAGON_EGG.defaultBlockState());
                    io.papermc.paper.event.block.DragonEggFormEvent eggEvent = new io.papermc.paper.event.block.DragonEggFormEvent(org.bukkit.craftbukkit.block.CraftBlock.at(this.level, eggPosition), eggState,
                        new org.bukkit.craftbukkit.boss.CraftDragonBattle(this));
                    // Paper end - Add DragonEggFormEvent
                    if (this.level.paperConfig().entities.behavior.enderDragonsDeathAlwaysPlacesDragonEgg || !this.previouslyKilled) { // Paper - Add toggle for always placing the dragon egg
                        // Paper start - Add DragonEggFormEvent
                        // this.level.setBlockAndUpdate(this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, EndPodiumFeature.getLocation(this.origin)), Blocks.DRAGON_EGG.defaultBlockState());
                    } else {
                        eggEvent.setCancelled(true);
                    }
                    if (eggEvent.callEvent()) {
                        eggEvent.getNewState().update(true);
                        // Paper end - Add DragonEggFormEvent
        """);
        source.insert("after EndDragonFight/removeAllGateways()", """

            // Paper start - More DragonBattle API
            public boolean spawnNewGatewayIfPossible() {
                if (!this.gateways.isEmpty()) {
                    this.spawnNewGateway();
                    return true;
                }
                return false;
            }

            public List<EndCrystal> getSpikeCrystals() {
                final List<EndCrystal> endCrystals = new java.util.ArrayList<>();
                for (final SpikeFeature.EndSpike spike : SpikeFeature.getSpikesForLevel(this.level)) {
                    endCrystals.addAll(this.level.getEntitiesOfClass(EndCrystal.class, spike.getTopBoundingBox()));
                }
                return endCrystals;
            }
            // Paper end - More DragonBattle API
        """);
        source.insert("before EndDragonFight/spawnExitPortal(boolean)/call place", """
                // Paper start - Prevent "softlocked" exit portal generation
                if (this.portalLocation.getY() <= this.level.getMinBuildHeight()) {
                    this.portalLocation = this.portalLocation.atY(this.level.getMinBuildHeight() + 1);
                }
                // Paper end - Prevent "softlocked" exit portal generation
        """);
        source.insert("after EndDragonFight/createNewDragon()/assignment", """
                    this.resetSpikeCrystals(); // Paper - Reset ender crystals on dragon spawn
        """);
        source.insert("after EndDragonFight/updateDragon(EnderDragon)/call setName", """
                        // Paper start - ensure reset EnderDragon boss event name
                    } else {
                        this.dragonEvent.setName(DEFAULT_BOSS_EVENT_NAME);
                        // Paper end - ensure reset EnderDragon boss event name
        """);
        source.insert("head EndDragonFight/tryRespawn()", """
                // Paper start - Perf: Do crystal-portal proximity check before entity lookup
                return this.tryRespawn(null);
            }

            public boolean tryRespawn(@Nullable BlockPos placedEndCrystalPos) { // placedEndCrystalPos is null if the tryRespawn() call was not caused by a placed end crystal
                // Paper end - Perf: Do crystal-portal proximity check before entity lookup
        """);
        source.insert("after EndDragonFight/tryRespawn()/if [2/4]", """

                    // Paper start - Perf: Do crystal-portal proximity check before entity lookup
                    if (placedEndCrystalPos != null) {
                        // The end crystal must be 0 or 1 higher than the portal origin
                        int dy = placedEndCrystalPos.getY() - blockposition.getY();
                        if (dy != 0 && dy != 1) {
                            return false;
                        }
                        // The end crystal must be within a distance of 1 in one planar direction, and 3 in the other
                        int dx = placedEndCrystalPos.getX() - blockposition.getX();
                        int dz = placedEndCrystalPos.getZ() - blockposition.getZ();
                        if (!((dx >= -1 && dx <= 1 && dz >= -3 && dz <= 3) || (dx >= -3 && dx <= 3 && dz >= -1 && dz <= 1))) {
                            return false;
                        }
                    }
                    // Paper end - Perf: Do crystal-portal proximity check before entity lookup
        """);
    }
}
