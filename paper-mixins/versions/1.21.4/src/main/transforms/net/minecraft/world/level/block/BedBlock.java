package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BedBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/use canSetSpawn", """
                    if (false && !canSetSpawn(level)) { // CraftBukkit - moved world and biome check into EntityHuman
        """);
        source.insert("before BedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call kickVillagerOutOfBed", """
                        if (!BedBlock.canSetSpawn(level)) return this.explodeBed(state, level, pos); // Paper - check explode first
        """);
        source.insert("before BedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call ifLeft", """
                        // CraftBukkit start
                        BlockState finaliblockdata = state;
                        BlockPos finalblockposition = pos;
                        // CraftBukkit end
        """);
        source.insert("after BedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/access ifLeft", """
                            // Paper start - PlayerBedFailEnterEvent
                            if (bedSleepingProblem != null) {
                                io.papermc.paper.event.player.PlayerBedFailEnterEvent event = new io.papermc.paper.event.player.PlayerBedFailEnterEvent((org.bukkit.entity.Player) player.getBukkitEntity(), io.papermc.paper.event.player.PlayerBedFailEnterEvent.FailReason.values()[bedSleepingProblem.ordinal()], org.bukkit.craftbukkit.block.CraftBlock.at(level, finalblockposition), !level.dimensionType().bedWorks(), io.papermc.paper.adventure.PaperAdventure.asAdventure(bedSleepingProblem.getMessage()));
                                if (!event.callEvent()) {
                                    return;
                                }
                                // Paper end - PlayerBedFailEnterEvent
                            // CraftBukkit start - handling bed explosion from below here
                            if (event.getWillExplode()) { // Paper - PlayerBedFailEnterEvent
                                this.explodeBed(finaliblockdata, level, finalblockposition);
                            } else
                            // CraftBukkit end
        """);
        source.replace("head BedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/block [12/12]", "tail BedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/block [12/12]", """
                                final net.kyori.adventure.text.Component message = event.getMessage(); // Paper - PlayerBedFailEnterEvent
                                if (message != null) player.displayClientMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(message), true); // Paper - PlayerBedFailEnterEvent
        """);
        source.insert("tail BedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/block [11/12]", """
                            } // Paper - PlayerBedFailEnterEvent
        """);
        source.insert("before BedBlock/canSetSpawn(Level)", """
            // CraftBukkit start
            private InteractionResult explodeBed(BlockState iblockdata, Level world, BlockPos blockposition) {
                {
                    {
                        org.bukkit.block.BlockState blockState = org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition).getState(); // CraftBukkit - capture BlockState before remove block
                        world.removeBlock(blockposition, false);
                        BlockPos blockposition1 = blockposition.relative(((Direction) iblockdata.getValue(BedBlock.FACING)).getOpposite());

                        if (world.getBlockState(blockposition1).getBlock() == this) {
                            world.removeBlock(blockposition1, false);
                        }

                        Vec3 vec3d = blockposition.getCenter();

                        world.explode(null, world.damageSources().badRespawnPointExplosion(vec3d, blockState), null, vec3d, 5.0F, true, Level.ExplosionInteraction.BLOCK); // CraftBukkit - add state
                        return InteractionResult.SUCCESS;
                     }
                 }
             }
            // CraftBukkit end

        """);
        source.insert("before BedBlock/setPlacedBy(Level, BlockPos, BlockState, LivingEntity, ItemStack)/access AIR", """
                    // CraftBukkit start - SPIGOT-7315: Don't updated if we capture block states
                    if (level.captureBlockStates) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
