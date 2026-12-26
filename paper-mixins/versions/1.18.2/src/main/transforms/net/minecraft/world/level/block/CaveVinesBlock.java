package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CaveVinesBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head CaveVinesBlock/getGrowIntoState(BlockState, Random)/block", "tail CaveVinesBlock/getGrowIntoState(BlockState, Random)", """
                // Paper start
                return this.getGrowIntoState(state, random, null);
        """);
        source.insert("after CaveVinesBlock/getGrowIntoState(BlockState, Random)", """

            @Override
            protected BlockState getGrowIntoState(BlockState state, Random random, Level level) {
                final boolean value = (level == null ? random.nextFloat() : random.nextFloat(100.00F / level.spigotConfig.glowBerryModifier)) < 0.11F;
                return super.getGrowIntoState(state, random).setValue(CaveVinesBlock.BERRIES, value);
            }
            // Paper end
        """);
    }
}
