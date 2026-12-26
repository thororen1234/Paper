package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LayeredCauldronBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity)/instance_of", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("before LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity)/use worldserver", "after LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity)/call handleEntityOnFireInside", """
                        if ((entity instanceof net.minecraft.world.entity.player.Player || worldserver.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) && entity.mayInteract(worldserver, pos)) { // Paper - Fixes MC-248588
                            if (this.handleEntityOnFireInsideWithEvent(state, world, pos, entity)) { // Paper - fix powdered snow cauldron extinguishing entities
        """);
        source.insert("before LayeredCauldronBlock/handleEntityOnFireInside(BlockState, Level, BlockPos, Entity)", """
            @io.papermc.paper.annotation.DoNotUse @Deprecated // Paper - fix powdered snow cauldron extinguishing entities; use #handleEntityOnFireInsideWithEvent
        """);
        source.insert("after LayeredCauldronBlock/handleEntityOnFireInside(BlockState, Level, BlockPos, Entity)", """
            // Paper start - fix powdered snow cauldron extinguishing entities
            protected boolean handleEntityOnFireInsideWithEvent(BlockState state, Level world, BlockPos pos, Entity entity) {
                if (this.precipitationType == Biome.Precipitation.SNOW) {
                    return LayeredCauldronBlock.lowerFillLevel((BlockState) Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, (Integer) state.getValue(LayeredCauldronBlock.LEVEL)), world, pos, entity, CauldronLevelChangeEvent.ChangeReason.EXTINGUISH);
                } else {
                    return LayeredCauldronBlock.lowerFillLevel(state, world, pos, entity, CauldronLevelChangeEvent.ChangeReason.EXTINGUISH);
                }
            }
            // Paper end - fix powdered snow cauldron extinguishing entities
        """);
        source.replace("before LayeredCauldronBlock/changeLevel(BlockState, Level, BlockPos, BlockState, Entity, CauldronLevelChangeEvent.ChangeReason)", "after LayeredCauldronBlock/changeLevel(BlockState, Level, BlockPos, BlockState, Entity, CauldronLevelChangeEvent.ChangeReason)/world", """
            // Paper start - Call CauldronLevelChangeEvent
            public static boolean changeLevel(BlockState iblockdata, Level world, BlockPos blockposition, BlockState newBlock, @javax.annotation.Nullable Entity entity, CauldronLevelChangeEvent.ChangeReason reason) { // Paper - entity is nullable
                return changeLevel(iblockdata, world, blockposition, newBlock, entity, reason, true);
            }

            public static boolean changeLevel(BlockState iblockdata, Level world, BlockPos blockposition, BlockState newBlock, @javax.annotation.Nullable Entity entity, CauldronLevelChangeEvent.ChangeReason reason, boolean sendGameEvent) { // Paper - entity is nullable
            // Paper end - Call CauldronLevelChangeEvent
        """);
        source.replace("LayeredCauldronBlock/changeLevel(BlockState, Level, BlockPos, BlockState, Entity, CauldronLevelChangeEvent.ChangeReason)/call of", """
                if (sendGameEvent) world.gameEvent((Holder) GameEvent.BLOCK_CHANGE, blockposition, GameEvent.Context.of(newBlock)); // Paper - Call CauldronLevelChangeEvent
        """);
    }
}
