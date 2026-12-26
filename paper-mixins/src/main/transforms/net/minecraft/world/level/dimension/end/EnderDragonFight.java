package io.papermc.paper.transforms.net.minecraft.world.level.dimension.end;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderDragonFight implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EnderDragonFight/call create", """
            public boolean emptyCrystalRespawnAllowed = false; // Paper - Support allowing the dragon to respawn if no crystals are found
        """);
        source.insert("before EnderDragonFight/init(ServerLevel, long, BlockPos)/call isEmpty", """
                // Paper start - Add config to disable ender dragon legacy check
                if (this.isDirty() && !level.paperConfig().entities.spawning.scanForLegacyEnderDragon) {
                    this.needsStateScanning = false;
                    this.dragonKilled = true;
                }
                // Paper end - Add config to disable ender dragon legacy check
        """);
        source.replace("EnderDragonFight/tick()/call isEmpty [2/2]", """
                        if (respawnCrystals.isEmpty() && !this.emptyCrystalRespawnAllowed) { // Paper - Support allowing the dragon to respawn if no crystals are found
        """);
        source.replace("EnderDragonFight/scanState()/logical_complement [1/2]", """
                    if (!activePortalExists && this.level.paperConfig().entities.behavior.shouldRemoveDragon) { // Paper - Toggle for removing existing dragon
        """);
        source.replace("EnderDragonFight/scanState()/call discard", "                dragon.discard(null); // CraftBukkit - add Bukkit remove cause\n");
        source.insert("before EnderDragonFight/setRespawnStage(DragonRespawnStage)/call createNewDragon", """
                    this.emptyCrystalRespawnAllowed = false; // Paper - Support allowing the dragon to respawn if no crystals are found
        """);
        source.replace("before EnderDragonFight/setDragonKilled(EnderDragon)/logical_complement", "after EnderDragonFight/setDragonKilled(EnderDragon)/call setBlockAndUpdate", """
                    // Paper start - Add DragonEggFormEvent
                    BlockPos eggPosition = this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, getPodiumLocation(this.origin));
                    org.bukkit.craftbukkit.block.CraftBlockState eggState = org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(this.level, eggPosition);
                    eggState.setBlock(Blocks.DRAGON_EGG.defaultBlockState());
                    io.papermc.paper.event.block.DragonEggFormEvent eggEvent = new io.papermc.paper.event.block.DragonEggFormEvent(
                        org.bukkit.craftbukkit.block.CraftBlock.at(this.level, eggPosition), eggState, new org.bukkit.craftbukkit.boss.CraftDragonBattle(this)
                    );
                    if (!this.level.paperConfig().entities.behavior.enderDragonsDeathAlwaysPlacesDragonEgg && this.hasPreviouslyKilledDragon) { // Paper - Add toggle for always placing the dragon egg
                        eggEvent.setCancelled(true);
                    }
                    if (eggEvent.callEvent()) {
                        ((org.bukkit.craftbukkit.block.CraftBlockState)eggEvent.getNewState()).place(net.minecraft.world.level.block.Block.UPDATE_ALL);
        """);
        source.insert("after EnderDragonFight/setDragonKilled(EnderDragon)/if [2/2]", "            // Paper end - Add DragonEggFormEvent\n");
        source.replace("EnderDragonFight/spawnNewGateway()/modifiers", """
            // Paper start - More DragonBattle API
            public List<EndCrystal> getSpikeCrystals() {
                final List<EndCrystal> crystals = new ArrayList<>();
                for (final EndSpikeFeature.EndSpike spike : EndSpikeFeature.getSpikesForLevel(this.level)) {
                    crystals.addAll(this.level.getEntitiesOfClass(EndCrystal.class, spike.getTopBoundingBox()));
                }
                return crystals;
            }
            // Paper end - More DragonBattle API

            public boolean spawnNewGateway() { // Paper - More DragonBattle API
        """);
        source.insert("after EnderDragonFight/spawnNewGateway()/call setDirty", "            return true; // Paper - More DragonBattle API\n");
        source.insert("after EnderDragonFight/spawnNewGateway()/if", "        return false; // Paper - More DragonBattle API\n");
        source.insert("after EnderDragonFight/spawnExitPortal(boolean)/if [1/2]", """
                // Paper start - Prevent "softlocked" exit portal generation
                else if (this.exitPortalLocation.getY() <= this.level.getMinY()) {
                    this.exitPortalLocation = this.exitPortalLocation.atY(this.level.getMinY() + 1);
                    this.setDirty();
                }
                // Paper end - Prevent "softlocked" exit portal generation
        """);
        source.insert("before EnderDragonFight/createNewDragon()/call setDirty", """
                    this.resetSpikeCrystals(); // Paper - Reset ender crystals on dragon spawn
        """);
        source.insert("after EnderDragonFight/updateDragon(EnderDragon)/call setName", """
                        // Paper start - ensure reset EnderDragon boss event name
                    } else {
                        this.dragonEvent.setName(EVENT_DISPLAY_NAME);
                        // Paper end - ensure reset EnderDragon boss event name
        """);
        source.insert("before EnderDragonFight/abortRespawnSequence()/access respawnStage", """
                this.emptyCrystalRespawnAllowed = false; // Paper - Support allowing the dragon to respawn if no crystals are found
        """);
        source.replace("EnderDragonFight/tryRespawn()/modifiers", """
            public boolean tryRespawn() { // CraftBukkit - return boolean
                // Paper start - Perf: Do crystal-portal proximity check before entity lookup
                return this.tryRespawn(null);
            }

            public boolean tryRespawn(@Nullable final BlockPos placedEndCrystalPos) { // placedEndCrystalPos is null if the tryRespawn() call was not caused by a placed end crystal
                // Paper end - Perf: Do crystal-portal proximity check before entity lookup
        """);
        source.insert("after EnderDragonFight/tryRespawn()/if [2/4]", """
                    // Paper start - Perf: Do crystal-portal proximity check before entity lookup
                    if (placedEndCrystalPos != null && !this.level.paperConfig().misc.allowRemoteEnderDragonRespawning) {
                        int dy = placedEndCrystalPos.getY() - location.getY();
                        if (dy != 0 && dy != 1) {
                            return false;
                        }

                        int dx = placedEndCrystalPos.getX() - location.getX();
                        int dz = placedEndCrystalPos.getZ() - location.getZ();
                        if (!((dx >= -1 && dx <= 1 && dz >= -4 && dz <= 4) || (dx >= -4 && dx <= 4 && dz >= -1 && dz <= 1))) {
                            return false;
                        }
                    }
                    // Paper end - Perf: Do crystal-portal proximity check before entity lookup
        """);
        source.replace("EnderDragonFight/tryRespawn()/return", "                    return false; // CraftBukkit - return value\n");
        source.replace("EnderDragonFight/tryRespawn()/call respawnDragon", "            return this.respawnDragon(crystals); // CraftBukkit - return value\n");
        source.insert("tail EnderDragonFight/tryRespawn()", "        return false; // CraftBukkit - return value\n");
        source.replace("EnderDragonFight/respawnDragon(List<EndCrystal>)/crystals", """
            public boolean respawnDragon(final List<EndCrystal> crystals) { // CraftBukkit - return boolean
        """);
        source.insert("after EnderDragonFight/respawnDragon(List<EndCrystal>)/call setDirty", "            return true; // CraftBukkit - return value\n");
        source.insert("tail EnderDragonFight/respawnDragon(List<EndCrystal>)", "        return false; // CraftBukkit - return value\n");
    }
}
