package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PalettedContainerFactory implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PalettedContainerFactory/biomeContainerCodec", "    , Codec<PalettedContainer<Holder<Biome>>> biomeContainerRWCodec // Paper\n");
        if (source.version().equals("26.3")) {
            source.replace("PalettedContainerFactory/create(RegistryAccess)/call codecRW", """
                        PalettedContainer.codecRW(BlockState.CODEC, blockStateStrategy, defaultBlockState, null), // Paper - Anti-Xray
            """);
            source.insert("after PalettedContainerFactory/create(RegistryAccess)/call codecRO", """
                        , PalettedContainer.codecRW(biomes.holderByNameCodec(), biomeStrategy, defaultBiome, null) // Paper // Paper - Anti-Xray
            """);
            source.replace("PalettedContainerFactory/createForBlockStates()/new PalettedContainer<>", """
                    // Paper start - Anti-Xray
                    return new PalettedContainer<>(this.defaultBlockState, this.blockStatesStrategy, null);
                }

                public PalettedContainer<BlockState> createForBlockStates(net.minecraft.world.level.@org.jspecify.annotations.Nullable Level level, net.minecraft.world.level.ChunkPos chunkPos, int chunkSectionY) {
                    net.minecraft.world.level.block.state.BlockState[] states = null;
                    if (level != null
                        // This check is needed because of a circular reference in ChunkPacketBlockControllerAntiXray when creating an empty chunk section
                        && level.chunkPacketBlockController != null) {
                        states = level.chunkPacketBlockController.getPresetBlockStates(level, chunkPos, chunkSectionY);
                    }
                    return new PalettedContainer<>(this.defaultBlockState, this.blockStatesStrategy, states);
            """);
            source.replace("PalettedContainerFactory/createForBiomes()/new PalettedContainer<>", """
                    return new PalettedContainer<>(this.defaultBiome, this.biomeStrategy, null);
                    // Paper end - Anti-Xray
            """);
        } else {
            source.replace("PalettedContainerFactory/create(Registry<Biome>)/call codecRW", """
                        PalettedContainer.codecRW(BlockState.CODEC, blockStateStrategy, defaultBlockState, null), // Paper - Anti-Xray
            """);
            source.insert("after PalettedContainerFactory/create(Registry<Biome>)/call codecRO [2/2]", """
                        , PalettedContainer.codecRW(biomes.holderByNameCodec(), biomeStrategy, defaultBiome, null) // Paper // Paper - Anti-Xray
            """);
            source.replace("PalettedContainerFactory/createForBlockStates()/new PalettedContainer<>", """
                    // Paper start - Anti-Xray
                    return new PalettedContainer<>(this.defaultBlockState, this.blockStatesStrategy, null);
                }

                public PalettedContainer<BlockState> createForBlockStates(net.minecraft.world.level.@org.jspecify.annotations.Nullable Level level, net.minecraft.world.level.ChunkPos chunkPos, int chunkSectionY) {
                    net.minecraft.world.level.block.state.BlockState[] states = null;
                    if (level != null
                        // This check is needed because of a circular reference in ChunkPacketBlockControllerAntiXray when creating an empty chunk section
                        && level.chunkPacketBlockController != null) {
                        states = level.chunkPacketBlockController.getPresetBlockStates(level, chunkPos, chunkSectionY);
                    }
                    return new PalettedContainer<>(this.defaultBlockState, this.blockStatesStrategy, states);
                    // Paper end - Anti-Xray
            """);
            source.replace("PalettedContainerFactory/createForNoiseBiomes()/new PalettedContainer<>", """
                    return new PalettedContainer<>(this.defaultBiome, this.noiseBiomeStrategy, null); // Paper - Anti-Xray
            """);
            source.replace("PalettedContainerFactory/createForBiomes()/new PalettedContainer<>", """
                    return new PalettedContainer<>(this.defaultBiome, this.biomeStrategy, null); // Paper - Anti-Xray
            """);
        }
    }
}
