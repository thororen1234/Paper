package io.papermc.paper.transforms.net.minecraft.world.level.dimension.end;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderDragonBattle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        import io.papermc.paper.event.block.DragonEggFormEvent; // Paper - DragonEggFormEvent
        """);
        source.replace("EnderDragonBattle/n", """
            private boolean n; private void setScanForLegacyFight(boolean scanForLegacyFight) { this.n = scanForLegacyFight; } private boolean scanForLegacyFight() { return this.n; } // Paper - OBFHELPER
        """);
        source.insert("after EnderDragonBattle/<init>(WorldServer, long, NBTTagCompound)/access n", """
                // Paper start
                setScanForLegacyFight(worldserver.paperConfig.scanForLegacyEnderDragon);
                if (!scanForLegacyFight()) dragonKilled = true;
                // Paper end
        """);
        source.replace("before EnderDragonBattle/g()/if [4/5]", "head EnderDragonBattle/g()/block [7/8]", """
                    if (!flag && this.world.paperConfig.shouldRemoveDragon) { // Paper
        """);
        source.replace("after EnderDragonBattle/a(EntityEnderDragon)/call n", "after EnderDragonBattle/a(EntityEnderDragon)/call getBlockData", """
                    // Paper start - DragonEggFormEvent
                    BlockPosition eggPosition = this.world.getHighestBlockYAt(HeightMap.Type.MOTION_BLOCKING, WorldGenEndTrophy.getPosition());
                    org.bukkit.craftbukkit.block.CraftBlock eggBlock = org.bukkit.craftbukkit.block.CraftBlock.at(this.world, eggPosition);
                    org.bukkit.craftbukkit.block.CraftBlockState eggState = new org.bukkit.craftbukkit.block.CraftBlockState(eggBlock);
                    eggState.setData(Blocks.DRAGON_EGG.getBlockData());
                    DragonEggFormEvent eggEvent = new DragonEggFormEvent(eggBlock, eggState,
                            new org.bukkit.craftbukkit.boss.CraftDragonBattle(this));
                    // Paper end - DragonEggFormEvent
                    if (this.world.paperConfig.enderDragonsDeathAlwaysPlacesDragonEgg || !this.previouslyKilled) { // Paper - always place dragon egg
                        // Paper start - DragonEggFormEvent
                        //this.world.setTypeUpdate(this.world.getHighestBlockYAt(HeightMap.Type.MOTION_BLOCKING, WorldGenEndTrophy.a), Blocks.DRAGON_EGG.getBlockData());
                    } else {
                        eggEvent.setCancelled(true);
        """);
        source.insert("after EnderDragonBattle/a(EntityEnderDragon)/if [2/2]", """
                    if (eggEvent.callEvent()) {
                        eggEvent.getNewState().update(true);
                    }
                    // Paper end - DragonEggFormEvent
        """);
        source.replace("before EnderDragonBattle/generateExitPortal(boolean)/call b", "tail EnderDragonBattle/generateExitPortal(boolean)", """
                worldgenendtrophy.b(WorldGenFeatureConfiguration.k).a(this.world, this.world.getChunkProvider().getChunkGenerator(), new Random(), this.exitPortalLocation); // Paper - decompile fix
        """);
        source.insert("before EnderDragonBattle/o()/return", """
                this.resetCrystals(); // Paper
        """);
    }
}
