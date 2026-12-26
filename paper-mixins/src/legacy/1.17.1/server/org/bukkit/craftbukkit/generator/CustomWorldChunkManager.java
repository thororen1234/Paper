package org.bukkit.craftbukkit.generator;

import com.google.common.base.Preconditions;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
//? if >= 1.18.2 {
import net.minecraft.core.Holder;
//?}
import net.minecraft.core.Registry;
import net.minecraft.world.level.biome.BiomeSource;
//? if >= 1.18.2 {
import net.minecraft.world.level.biome.Climate;
//?}
import org.bukkit.block.Biome;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.WorldInfo;

public class CustomWorldChunkManager extends BiomeSource {

    private final WorldInfo worldInfo;
    private final BiomeProvider biomeProvider;
    private final Registry<net.minecraft.world.level.biome.Biome> registry;

    //? if >= 1.18.2 {
    private static List<Holder<net.minecraft.world.level.biome.Biome>> biomeListToBiomeBaseList(List<Biome> biomes, Registry<net.minecraft.world.level.biome.Biome> registry) {
        List<Holder<net.minecraft.world.level.biome.Biome>> biomeBases = new ArrayList<>();
    //?} else {
    /*private static List<net.minecraft.world.level.biome.Biome> biomeListToBiomeBaseList(List<Biome> biomes, Registry<net.minecraft.world.level.biome.Biome> registry) {
        List<net.minecraft.world.level.biome.Biome> biomeBases = new ArrayList<>();
    *///?}

        for (Biome biome : biomes) {
            Preconditions.checkArgument(biome != Biome.CUSTOM, "Cannot use the biome %s", biome);
            biomeBases.add(CraftBlock.biomeToBiomeBase(registry, biome));
        }

        return biomeBases;
    }

    public CustomWorldChunkManager(WorldInfo worldInfo, BiomeProvider biomeProvider, Registry<net.minecraft.world.level.biome.Biome> registry) {
        super(CustomWorldChunkManager.biomeListToBiomeBaseList(biomeProvider.getBiomes(worldInfo), registry));

        this.worldInfo = worldInfo;
        this.biomeProvider = biomeProvider;
        this.registry = registry;
    }

    @Override
    protected Codec<? extends BiomeSource> codec() {
        throw new UnsupportedOperationException("Cannot serialize CustomWorldChunkManager");
    }

    @Override
    public BiomeSource withSeed(long seed) {
        //? if >= 1.18.2 {
        return this; // Paper - Since this doesn't take a seed, no need to throw UOE
        //?} else {
        /*// TODO check method further
        throw new UnsupportedOperationException("Cannot copy CustomWorldChunkManager");
        *///?}
    }

    @Override
    //? if >= 1.18.2 {
    public Holder<net.minecraft.world.level.biome.Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler noise) {
        Biome biome = this.biomeProvider.getBiome(worldInfo, x << 2, y << 2, z << 2);
    //?} else {
    /*public net.minecraft.world.level.biome.Biome getNoiseBiome(int biomeX, int biomeY, int biomeZ) {
        Biome biome = this.biomeProvider.getBiome(worldInfo, biomeX << 2, biomeY << 2, biomeZ << 2);
    *///?}
        Preconditions.checkArgument(biome != Biome.CUSTOM, "Cannot set the biome to %s", biome);

        return CraftBlock.biomeToBiomeBase(registry, biome);
    }
}
