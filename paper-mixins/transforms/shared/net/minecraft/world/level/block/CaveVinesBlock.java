package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CaveVinesBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CaveVinesBlock/getGrowIntoState(BlockState, RandomSource)/call setValue", """
                // Paper start - Fix Spigot growth modifiers
                return this.getGrowIntoState(growFromState, random, null);
        """);
        if (source.version().equals("26.3")) {
            source.insert("before CaveVinesBlock/getCloneItemStack(LevelReader, BlockPos, BlockState, boolean)", """
                @Override
                protected BlockState getGrowIntoState(BlockState growFromState, RandomSource random, @org.jspecify.annotations.Nullable Level level) {
                    final boolean value = random.nextFloat() < (level != null ? (0.11F * (level.spigotConfig.glowBerryModifier / 100.0F)) : 0.11F);
                    return super.getGrowIntoState(growFromState, random).setValue(CaveVinesBlock.BERRIES, value);
                }
                // Paper end - Fix Spigot growth modifiers

            """);
        } else {
            source.insert("before CaveVinesBlock/getCloneItemStack(LevelReader, BlockPos, BlockState, boolean)", """
                @Override
                protected BlockState getGrowIntoState(BlockState growFromState, RandomSource random, @org.jspecify.annotations.Nullable Level level) {
                    final boolean value = random.nextFloat() < (level != null ? (0.11F * (level.paperConfig().growthModifiers.glowBerry / 100.0F)) : 0.11F);
                    return super.getGrowIntoState(growFromState, random).setValue(CaveVinesBlock.BERRIES, value);
                }
                // Paper end - Fix Spigot growth modifiers

            """);
        }
    }
}
