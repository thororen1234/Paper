package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BedBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BedBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/conditional_and", """
                        final org.bukkit.block.BlockState explodedBlockState = org.bukkit.craftbukkit.block.CraftBlockStates.getUnplacedBlockState(world, pos, state); // Paper - add exploded state (this won't be called due to the false, but it's good for reference)
        """);
        source.replace("BedBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call explode", """
                        world.explode((Entity) null, world.damageSources().badRespawnPointExplosion(vec3d, explodedBlockState), (ExplosionDamageCalculator) null, vec3d, 5.0F, true, Level.ExplosionInteraction.BLOCK); // Paper - add exploded state
        """);
        source.insert("before BedBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call kickVillagerOutOfBed", """
                        if (!BedBlock.canSetSpawn(world)) return this.explodeBed(state, world, pos); // Paper - check explode first
        """);
        source.insert("after BedBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call startSleepInBed", """
                            // Paper start - PlayerBedFailEnterEvent
                            if (entityhuman_enumbedresult != null) {
                                io.papermc.paper.event.player.PlayerBedFailEnterEvent event = new io.papermc.paper.event.player.PlayerBedFailEnterEvent((org.bukkit.entity.Player) player.getBukkitEntity(), io.papermc.paper.event.player.PlayerBedFailEnterEvent.FailReason.values()[entityhuman_enumbedresult.ordinal()], org.bukkit.craftbukkit.block.CraftBlock.at(world, finalblockposition), !world.dimensionType().bedWorks(), io.papermc.paper.adventure.PaperAdventure.asAdventure(entityhuman_enumbedresult.getMessage()));
                                if (!event.callEvent()) {
                                    return;
                                }
                                // Paper end - PlayerBedFailEnterEvent
        """);
        source.replace("BedBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call bedWorks", """
                            if (event.getWillExplode()) { // Paper - PlayerBedFailEnterEvent
        """);
        source.replace("head BedBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/block [13/13]", "tail BedBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/block [13/13]", """
                                final net.kyori.adventure.text.Component message = event.getMessage(); // Paper - PlayerBedFailEnterEvent
                                if (message != null) player.displayClientMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(message), true); // Paper - PlayerBedFailEnterEvent
        """);
        source.insert("after BedBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/if [8/8]", """
                            } // Paper - PlayerBedFailEnterEvent
        """);
        source.insert("head BedBlock/explodeBed(BlockState, Level, BlockPos)/block [3/4]", """
                        final org.bukkit.block.BlockState explodedBlockState = org.bukkit.craftbukkit.block.CraftBlockStates.getUnplacedBlockState(world, blockposition, iblockdata); // Paper - add exploded state
        """);
        source.replace("before BedBlock/explodeBed(BlockState, Level, BlockPos)/call explode", "before BedBlock/explodeBed(BlockState, Level, BlockPos)/return", """
                        world.explode((Entity) null, world.damageSources().badRespawnPointExplosion(vec3d, explodedBlockState), (ExplosionDamageCalculator) null, vec3d, 5.0F, true, Level.ExplosionInteraction.BLOCK); // Paper - add exploded state
        """);
        source.replace("head BedBlock/canSetSpawn(Level)", "tail BedBlock/canSetSpawn(Level)", """
                return world.dimensionType().bedWorks(); // Paper - actually check if the bed works
        """);
    }
}
