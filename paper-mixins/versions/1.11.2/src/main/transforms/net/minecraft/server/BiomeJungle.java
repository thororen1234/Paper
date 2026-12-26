package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BiomeJungle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BiomeJungle/a(World, Random, BlockPosition)/j", "after BiomeJungle/a(World, Random, BlockPosition)/k", """
                // Paper start - Don't allow a 0 height
                int height = world.getHighestBlockYAt(blockposition.add(i, 0, j)).getY() * 2;
                if (height < 1) height = 1;
                int k = random.nextInt(height);
                // Paper end
        """);
    }
}
