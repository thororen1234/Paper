package io.papermc.paper.transforms.net.minecraft.world.level.block.state;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IBlockData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before IBlockData/<init>(Block, ImmutableMap<IBlockState<?>, Comparable<?>>, MapCodec<IBlockData>)", """

            // Paper start - optimise getType calls
            org.bukkit.Material cachedMaterial;

            public final org.bukkit.Material getBukkitMaterial() {
                if (this.cachedMaterial == null) {
                    this.cachedMaterial = org.bukkit.craftbukkit.util.CraftMagicNumbers.getMaterial(this.getBlock());
                }

                return this.cachedMaterial;
            }
            // Paper end - optimise getType calls

        """);
    }
}
