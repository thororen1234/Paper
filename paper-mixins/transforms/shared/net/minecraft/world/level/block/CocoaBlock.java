package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CocoaBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("CocoaBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt", """
                    if (level.getRandom().nextFloat() < (level.spigotConfig.cocoaModifier / (100.0F * 5))) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        } else {
            source.replace("CocoaBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt", """
                    if (level.getRandom().nextFloat() < (level.paperConfig().growthModifiers.cocoa / (100.0F * 5))) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        }
        source.replace("CocoaBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, state.setValue(AGE, age + 1), Block.UPDATE_CLIENTS); // CraftBukkit
        """);
        source.replace("CocoaBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState, BonemealSource)/call setBlock", """
                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, state.setValue(AGE, state.getValue(AGE) + 1), Block.UPDATE_CLIENTS); // CraftBukkit
        """);
    }
}
