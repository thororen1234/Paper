package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetherWartBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("NetherWartBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt", """
                    if (age < 3 && random.nextFloat() < (level.spigotConfig.wartModifier / (100.0F * 10))) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        } else {
            source.replace("NetherWartBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt", """
                    if (age < 3 && random.nextFloat() < (level.paperConfig().growthModifiers.netherWart / (100.0F * 10))) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        }
        source.replace("NetherWartBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, state, Block.UPDATE_CLIENTS); // CraftBukkit
        """);
    }
}
