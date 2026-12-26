package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CaveVinesBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head CaveVinesBlock/getGrowIntoState(BlockState, RandomSource)/block", "tail CaveVinesBlock/getGrowIntoState(BlockState, RandomSource)", """
                // Paper start - Fix Spigot growth modifiers
                return this.getGrowIntoState(state, random, null);
        """);
        source.insert("after CaveVinesBlock/getGrowIntoState(BlockState, RandomSource)", """
            @Override
            protected BlockState getGrowIntoState(BlockState state, RandomSource random, @javax.annotation.Nullable Level level) {
                final boolean value = random.nextFloat() < (level != null ? (0.11F * (level.spigotConfig.glowBerryModifier / 100.0F)) : 0.11F);
                return super.getGrowIntoState(state, random).setValue(CaveVinesBlock.BERRIES, value);
            }
            // Paper end - Fix Spigot growth modifiers
        """);
    }
}
