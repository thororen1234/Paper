package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CauldronBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/access WATER_CAULDRON", """
                        // Paper start - Call CauldronLevelChangeEvent
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleCauldronLevelChangeEvent(level, pos, Blocks.WATER_CAULDRON.defaultBlockState(), null, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) { // avoid duplicate game event
                            return;
                        }
                        // Paper end - Call CauldronLevelChangeEvent
        """);
        source.replace("CauldronBlock/handlePrecipitation(BlockState, Level, BlockPos, Biome.Precipitation)/access POWDER_SNOW_CAULDRON", """
                        // Paper start - Call CauldronLevelChangeEvent
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleCauldronLevelChangeEvent(level, pos, Blocks.POWDER_SNOW_CAULDRON.defaultBlockState(), null, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) { // avoid duplicate game event
                            return;
                        }
                        // Paper end - Call CauldronLevelChangeEvent
        """);
        source.replace("CauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/call setBlockAndUpdate [1/2]", """
                    // Paper start - Call CauldronLevelChangeEvent; don't send level event or game event if cancelled
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleCauldronLevelChangeEvent(level, pos, newState, null, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) { // CraftBukkit
                        return;
                    }
                    // Paper end - Call CauldronLevelChangeEvent
        """);
        source.replace("CauldronBlock/receiveStalactiteDrip(BlockState, Level, BlockPos, Fluid)/call setBlockAndUpdate [2/2]", """
                    // Paper start - Call CauldronLevelChangeEvent; don't send level event or game event if cancelled
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleCauldronLevelChangeEvent(level, pos, newState, null, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) { // CraftBukkit
                        return;
                    }
                    // Paper end - Call CauldronLevelChangeEvent
        """);
    }
}
