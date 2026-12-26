package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LayeredCauldronBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity)/instance_of", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("before LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity)/call clearFire", "after LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity)/call handleEntityOnFireInside", """
                    // CraftBukkit start - moved down
                    // entity.clearFire();
                    if ((entity instanceof net.minecraft.world.entity.player.Player || serverLevel.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) && entity.mayInteract(serverLevel, pos)) { // Paper - Fixes MC-248588
                        if (this.handleEntityOnFireInside(state, level, pos, entity)) { // Paper - fix powdered snow cauldron extinguishing entities
                            entity.clearFire();
                        }
                    // CraftBukkit end
        """);
        source.replace("before LayeredCauldronBlock/handleEntityOnFireInside(BlockState, Level, BlockPos)", "after LayeredCauldronBlock/handleEntityOnFireInside(BlockState, Level, BlockPos)/pos", """
            // CraftBukkit start
            private boolean handleEntityOnFireInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        """);
        source.replace("LayeredCauldronBlock/handleEntityOnFireInside(BlockState, Level, BlockPos)/use LEVEL", """
                    return LayeredCauldronBlock.lowerFillLevel((BlockState) Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, (Integer) state.getValue(LayeredCauldronBlock.LEVEL)), level, pos, entity, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.EXTINGUISH); // CraftBukkit
        """);
        source.replace("head LayeredCauldronBlock/handleEntityOnFireInside(BlockState, Level, BlockPos)/block [3/3]", "tail LayeredCauldronBlock/handleEntityOnFireInside(BlockState, Level, BlockPos)/block [3/3]", """
                    return LayeredCauldronBlock.lowerFillLevel(state, level, pos, entity, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.EXTINGUISH); // CraftBukkit
        """);
        source.replace("head LayeredCauldronBlock/lowerFillLevel(BlockState, Level, BlockPos)", "tail LayeredCauldronBlock/lowerFillLevel(BlockState, Level, BlockPos)", """
                // CraftBukkit start
                LayeredCauldronBlock.lowerFillLevel(state, level, pos, null, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.UNKNOWN);
        """);
        source.insert("after LayeredCauldronBlock/lowerFillLevel(BlockState, Level, BlockPos)", """
            public static boolean lowerFillLevel(BlockState state, Level level, BlockPos BlockPos, Entity entity, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason reason) {
                int i = (Integer) state.getValue(LayeredCauldronBlock.LEVEL) - 1;
                BlockState iblockdata1 = i == 0 ? Blocks.CAULDRON.defaultBlockState() : (BlockState) state.setValue(LayeredCauldronBlock.LEVEL, i);

                return LayeredCauldronBlock.changeLevel(level, BlockPos, iblockdata1, entity, reason);
             }

            // CraftBukkit start
            // Paper start - Call CauldronLevelChangeEvent
            public static boolean changeLevel(Level world, BlockPos pos, BlockState newBlock, @javax.annotation.Nullable Entity entity, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason reason) { // Paper - entity is nullable
                return changeLevel(world, pos, newBlock, entity, reason, true);
            }

            public static boolean changeLevel(Level world, BlockPos pos, BlockState newBlock, @javax.annotation.Nullable Entity entity, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason reason, boolean sendGameEvent) { // Paper - entity is nullable
                // Paper end - Call CauldronLevelChangeEvent
                org.bukkit.craftbukkit.block.CraftBlockState newState = org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(world, pos);
                newState.setData(newBlock);

                org.bukkit.event.block.CauldronLevelChangeEvent event = new org.bukkit.event.block.CauldronLevelChangeEvent(
                        org.bukkit.craftbukkit.block.CraftBlock.at(world, pos),
                        (entity == null) ? null : entity.getBukkitEntity(), reason, newState
                );
                if (!event.callEvent()) {
                    return false;
                }
                newState.update(true);
                if (sendGameEvent) world.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(newBlock)); // Paper - Call CauldronLevelChangeEvent
                return true;
            }
            // CraftBukkit end
        """);
        source.replace("before LayeredCauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/call setBlockAndUpdate", "after LayeredCauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/call of", """
                    LayeredCauldronBlock.changeLevel(level, pos, blockState, null, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL); // CraftBukkit
        """);
        source.replace("before LayeredCauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/call setBlockAndUpdate", "after LayeredCauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/call of", """
                    // CraftBukkit start
                    if (!LayeredCauldronBlock.changeLevel(level, pos, blockState, null, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
