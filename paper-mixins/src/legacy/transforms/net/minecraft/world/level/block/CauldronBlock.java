package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CauldronBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.20.6 {
        source.insert("after CauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/access RAIN",
        //?} else {
        /*source.replace("after CauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/access RAIN", "after CauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/access WATER_CAULDRON",
        *///?}
            """
                        // Paper start - Call CauldronLevelChangeEvent
                        if (!LayeredCauldronBlock.changeLevel(state, world, pos, Blocks.WATER_CAULDRON.defaultBlockState(), null, CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL, false)) { // avoid duplicate game event
                            return;
                        }
                        // Paper end - Call CauldronLevelChangeEvent
        """);
        //? if >= 1.20.6 {
        source.insert("after CauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/access SNOW",
        //?} else {
        /*source.replace("after CauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/access SNOW", "after CauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/access POWDER_SNOW_CAULDRON",
        *///?}
            """
                        // Paper start - Call CauldronLevelChangeEvent
                        if (!LayeredCauldronBlock.changeLevel(state, world, pos, Blocks.POWDER_SNOW_CAULDRON.defaultBlockState(), null, CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL, false)) { // avoid duplicate game event
                            return;
                        }
                        // Paper end - Call CauldronLevelChangeEvent
        """);
        source.replace("after CauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/access WATER_CAULDRON", "after CauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/null_literal [1/2]", """
                    // Paper start - Call CauldronLevelChangeEvent; don't send level event or game event if cancelled
                    if (!LayeredCauldronBlock.changeLevel(state, world, pos, iblockdata1, null, CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) { // CraftBukkit
                        return;
                    }
                    // Paper end - Call CauldronLevelChangeEvent
        """);
        source.replace("after CauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/access LAVA_CAULDRON", "after CauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/null_literal [2/2]", """
                    // Paper start - Call CauldronLevelChangeEvent; don't send level event or game event if cancelled
                    if (!LayeredCauldronBlock.changeLevel(state, world, pos, iblockdata1, null, CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) { // CraftBukkit
                        return;
                    }
                    // Paper end - Call CauldronLevelChangeEvent
        """);
    }
}
