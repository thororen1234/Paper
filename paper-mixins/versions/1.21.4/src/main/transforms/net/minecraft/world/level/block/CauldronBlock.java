package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CauldronBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/access WATER_CAULDRON", """
                        // Paper start - Call CauldronLevelChangeEvent
                        if (!LayeredCauldronBlock.changeLevel(level, pos, Blocks.WATER_CAULDRON.defaultBlockState(), null, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL, false)) { // avoid duplicate game event
                            return;
                        }
                        // Paper end - Call CauldronLevelChangeEvent
        """);
        source.insert("before CauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/access POWDER_SNOW_CAULDRON", """
                        // Paper start - Call CauldronLevelChangeEvent
                        if (!LayeredCauldronBlock.changeLevel(level, pos, Blocks.POWDER_SNOW_CAULDRON.defaultBlockState(), null, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL, false)) { // avoid duplicate game event
                            return;
                        }
                        // Paper end - Call CauldronLevelChangeEvent
        """);
        source.replace("after CauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/access WATER_CAULDRON", "after CauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/call of [1/2]", """
                    // Paper start - Call CauldronLevelChangeEvent; don't send level event or game event if cancelled
                    if (!LayeredCauldronBlock.changeLevel(level, pos, blockState, null, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) { // CraftBukkit
                        return;
                    }
                    // Paper end - Call CauldronLevelChangeEvent
        """);
        source.replace("after CauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/access LAVA_CAULDRON", "after CauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/call of [2/2]", """
                    // Paper start - Call CauldronLevelChangeEvent; don't send level event or game event if cancelled
                    if (!LayeredCauldronBlock.changeLevel(level, pos, blockState, null, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) { // CraftBukkit
                        return;
                    }
                    // Paper end - Call CauldronLevelChangeEvent
        """);
    }
}
