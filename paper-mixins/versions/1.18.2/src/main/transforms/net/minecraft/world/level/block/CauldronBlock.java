package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CauldronBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/access RAIN", "after CauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/access WATER_CAULDRON", """
                        // Paper start - call event for initial fill
                        if (!LayeredCauldronBlock.changeLevel(state, world, pos, Blocks.WATER_CAULDRON.defaultBlockState(), null, CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) {
                            return;
                        }
                        // Paper end
        """);
        source.replace("after CauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/access SNOW", "after CauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/access POWDER_SNOW_CAULDRON", """
                        // Paper start - call event for initial fill
                        if (!LayeredCauldronBlock.changeLevel(state, world, pos, Blocks.POWDER_SNOW_CAULDRON.defaultBlockState(), null, CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) {
                            return;
                        }
                        // Paper end
        """);
        source.replace("after CauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/access WATER", "after CauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/access WATER_CAULDRON", """
                    // Paper start - don't send level event or game event if cancelled
                    if (!LayeredCauldronBlock.changeLevel(state, world, pos, Blocks.WATER_CAULDRON.defaultBlockState(), null, CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) { // CraftBukkit
                        return;
                    }
                    // Paper end
        """);
        source.replace("after CauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/access LAVA", "after CauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/access LAVA_CAULDRON", """
                    // Paper start - don't send level event or game event if cancelled
                    if (!LayeredCauldronBlock.changeLevel(state, world, pos, Blocks.LAVA_CAULDRON.defaultBlockState(), null, CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) { // CraftBukkit
                        return;
                    }
                    // Paper end
        """);
    }
}
