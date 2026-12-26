package io.papermc.paper.transforms.net.minecraft.world.level.block.state;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.20.6 {
            "before BlockState/<init>(Block, Reference2ObjectArrayMap<Property<?>, Comparable<?>>, MapCodec<BlockState>)",
            //?} else {
            /*"before BlockState/<init>(Block, ImmutableMap<Property<?>, Comparable<?>>, MapCodec<BlockState>)",
            *///?}
            """
            // Paper start - optimise getType calls
            org.bukkit.Material cachedMaterial;

            public final org.bukkit.Material getBukkitMaterial() {
                if (this.cachedMaterial == null) {
                    this.cachedMaterial = org.bukkit.craftbukkit.block.CraftBlockType.minecraftToBukkit(this.getBlock());
                }
                return this.cachedMaterial;
            }
            // Paper end - optimise getType calls
        """);
    }
}
