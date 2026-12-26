package io.papermc.paper.transforms.net.minecraft.world.level.dimension.end;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndDragonFight implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EndDragonFight/type_cast", """
            private static final Component DEFAULT_BOSS_EVENT_NAME = Component.translatable("entity.minecraft.ender_dragon"); // Paper - reset EnderDragon boss event name
        """);
        source.replace("EndDragonFight/access PINK", """
                    DEFAULT_BOSS_EVENT_NAME, BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.PROGRESS // Paper - reset EnderDragon boss event name
        """);
        source.replace("after EndDragonFight/<init>(ServerLevel, long, EndDragonFight.Data, BlockPos)/if", "before EndDragonFight/<init>(ServerLevel, long, EndDragonFight.Data, BlockPos)/access portalLocation", """
                // Paper start - Add config to disable ender dragon legacy check
                if (data == EndDragonFight.Data.DEFAULT && !level.paperConfig().entities.spawning.scanForLegacyEnderDragon) {
                    this.needsStateScanning = false;
                    this.dragonKilled = true;
                }
                // Paper end - Add config to disable ender dragon legacy check
        """);
        source.replace("before EndDragonFight/scanState()/if [4/5]", "after EndDragonFight/scanState()/parenthesized [4/5]", """
                    if (!hasActiveExitPortal && this.level.paperConfig().entities.behavior.shouldRemoveDragon) { // Paper - Toggle for removing existing dragon
        """);
        source.replace("EndDragonFight/scanState()/call discard", """
                        enderDragon.discard(null); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("before EndDragonFight/setDragonKilled(EnderDragon)/logical_complement", "after EndDragonFight/setDragonKilled(EnderDragon)/call setBlockAndUpdate", """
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
        source.insert("before EndDragonFight/spawnNewGateway()", """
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
                if (this.portalLocation.getY() <= this.level.getMinY()) {
                    this.portalLocation = this.portalLocation.atY(this.level.getMinY() + 1);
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
        source.replace("before EndDragonFight/tryRespawn()", "after EndDragonFight/tryRespawn()/modifiers", """
            public boolean tryRespawn() { // CraftBukkit - return boolean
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
                        int dy = placedEndCrystalPos.getY() - blockPos.getY();
                        if (dy != 0 && dy != 1) {
                            return false;
                        }
                        // The end crystal must be within a distance of 1 in one planar direction, and 3 in the other
                        int dx = placedEndCrystalPos.getX() - blockPos.getX();
                        int dz = placedEndCrystalPos.getZ() - blockPos.getZ();
                        if (!((dx >= -1 && dx <= 1 && dz >= -3 && dz <= 3) || (dx >= -3 && dx <= 3 && dz >= -1 && dz <= 1))) {
                            return false;
                        }
                    }
                    // Paper end - Perf: Do crystal-portal proximity check before entity lookup

        """);
        source.replace("EndDragonFight/tryRespawn()/return", """
                            return false; // CraftBukkit - return value
        """);
        source.replace("EndDragonFight/tryRespawn()/call respawnDragon", """
                    return this.respawnDragon(list); // CraftBukkit - return value
        """);
        source.insert("tail EndDragonFight/tryRespawn()", """
                return false; // CraftBukkit - return value
        """);
        source.replace("before EndDragonFight/respawnDragon(List<EndCrystal>)", "after EndDragonFight/respawnDragon(List<EndCrystal>)/crystals", """
            public boolean respawnDragon(List<EndCrystal> crystals) { // CraftBukkit - return boolean
        """);
        source.insert("after EndDragonFight/respawnDragon(List<EndCrystal>)/use crystals", """
                    return true; // CraftBukkit - return value
        """);
        source.insert("tail EndDragonFight/respawnDragon(List<EndCrystal>)", """
                return false; // CraftBukkit - return value
        """);
    }
}
