package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LayeredCauldronBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/instance_of", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("before LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call isOnFire", "after LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call handleEntityOnFireInside", """
                        if (e.isOnFire() && (e instanceof net.minecraft.world.entity.player.Player || serverLevel.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING)) && e.mayInteract(serverLevel, blockPos)) { // Paper - Fixes MC-248588
                            // Paper start - Call CauldronLevelChangeEvent
                            if (this.handleEntityOnFireInside(state, level, blockPos, e)) { // Paper - track entity
                                InsideBlockEffectType.EXTINGUISH.effect().affect(e, blockPos); // apply extinguishing if event was not cancelled.
                            }
                            // Paper end - Call CauldronLevelChangeEvent
        """);
        source.replace("LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call apply", """
                // effectApplier.apply(InsideBlockEffectType.EXTINGUISH); // Paper - manually applied above - CauldronLevelChangeEvent - delay to not extinguish when event is cancelled
        """);
        source.replace("LayeredCauldronBlock/handleEntityOnFireInside(BlockState, Level, BlockPos)/pos", """
            // CraftBukkit start
            private boolean handleEntityOnFireInside(final BlockState state, final Level level, final BlockPos pos, @org.jspecify.annotations.Nullable Entity entity) {
        """);
        source.replace("LayeredCauldronBlock/handleEntityOnFireInside(BlockState, Level, BlockPos)/call setValue", """
                    return lowerFillLevel(Blocks.WATER_CAULDRON.defaultBlockState().setValue(LEVEL, state.getValue(LEVEL)), level, pos, entity, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.EXTINGUISH); // CraftBukkit
        """);
        source.replace("LayeredCauldronBlock/handleEntityOnFireInside(BlockState, Level, BlockPos)/call lowerFillLevel [2/2]", """
                    return lowerFillLevel(state, level, pos, entity, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.EXTINGUISH); // CraftBukkit
        """);
        source.insert("before LayeredCauldronBlock/lowerFillLevel(BlockState, Level, BlockPos)/call getValue", """
                // Paper start - Call CauldronLevelChangeEvent
                lowerFillLevel(state, level, pos, null, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.UNKNOWN);
            }

            public static boolean lowerFillLevel(BlockState state, Level level, BlockPos pos, @org.jspecify.annotations.Nullable Entity entity, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason reason) {
                // Paper end - Call CauldronLevelChangeEvent
        """);
        source.replace("before LayeredCauldronBlock/lowerFillLevel(BlockState, Level, BlockPos)/call setBlockAndUpdate", "after LayeredCauldronBlock/lowerFillLevel(BlockState, Level, BlockPos)/call of", """
                // Paper start - Call CauldronLevelChangeEvent
                boolean success = org.bukkit.craftbukkit.event.CraftEventFactory.handleCauldronLevelChangeEvent(level, pos, newState, entity, reason);
                if (success) level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(newState));
                return success;
                // Paper end - Call CauldronLevelChangeEvent
        """);
        source.replace("LayeredCauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/call setBlockAndUpdate", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleCauldronLevelChangeEvent(level, pos, newState, null, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("LayeredCauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/call setBlockAndUpdate", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleCauldronLevelChangeEvent(level, pos, newState, null, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
