package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LayeredCauldronBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("before LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity)/call mayInteract", "before LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity)/return", """
                    if ((entity instanceof net.minecraft.world.entity.player.Player || world.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) && entity.mayInteract(world, pos)) { // Paper - Fixes MC-248588
                        if (!this.handleEntityOnFireInsideWithEvent(state, world, pos, entity)) { // Paper - fix powdered snow cauldron extinguishing entities
        """);
        source.insert("before LayeredCauldronBlock/handleEntityOnFireInside(BlockState, Level, BlockPos)", """
            @io.papermc.paper.annotation.DoNotUse @Deprecated // Paper - fix powdered snow cauldron extinguishing entities; use #handleEntityOnFireInsideWithEvent
        """);
        source.insert("after LayeredCauldronBlock/handleEntityOnFireInside(BlockState, Level, BlockPos)", """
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
        source.replace("before LayeredCauldronBlock/changeLevel(BlockState, Level, BlockPos, BlockState, Entity, CauldronLevelChangeEvent.ChangeReason)", "head LayeredCauldronBlock/changeLevel(BlockState, Level, BlockPos, BlockState, Entity, CauldronLevelChangeEvent.ChangeReason)", """
            // Paper start - Call CauldronLevelChangeEvent
            public static boolean changeLevel(BlockState iblockdata, Level world, BlockPos blockposition, BlockState newBlock, @javax.annotation.Nullable Entity entity, CauldronLevelChangeEvent.ChangeReason reason) { // Paper - entity is nullable
                return changeLevel(iblockdata, world, blockposition, newBlock, entity, reason, true);
            }

            public static boolean changeLevel(BlockState iblockdata, Level world, BlockPos blockposition, BlockState newBlock, @javax.annotation.Nullable Entity entity, CauldronLevelChangeEvent.ChangeReason reason, boolean sendGameEvent) { // Paper - entity is nullable
            // Paper end - Call CauldronLevelChangeEvent
        """);
        source.replace("LayeredCauldronBlock/changeLevel(BlockState, Level, BlockPos, BlockState, Entity, CauldronLevelChangeEvent.ChangeReason)/call of",
        //? if >= 1.20.6 {
            """
                if (sendGameEvent) world.gameEvent((Holder) GameEvent.BLOCK_CHANGE, blockposition, GameEvent.Context.of(newBlock)); // Paper - Call CauldronLevelChangeEvent
        """);
        //?} else {
        /*    """
                if (sendGameEvent) world.gameEvent(GameEvent.BLOCK_CHANGE, blockposition, GameEvent.Context.of(newBlock)); // Paper - Call CauldronLevelChangeEvent
        """);
        *///?}
    }
}
