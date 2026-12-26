package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenGroundBush implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.14.4 {
            "tail WorldGenGroundBush/a(Set<BlockPosition>, VirtualLevelWritable, Random, BlockPosition, StructureBoundingBox)/block [2/7]",
            //?} else if >= 1.13.2 {
            /*"tail WorldGenGroundBush/a(Set<BlockPosition>, GeneratorAccess, Random, BlockPosition)/block [3/8]",
            *///?} else {
            /*"tail WorldGenGroundBush/generate(World, Random, BlockPosition)/block [3/8]",
            *///?}
            """
                // CraftBukkit start - Return false if gen was unsuccessful
                } else {
                    return false;
        """);
        source.insert(
            //? if >= 1.14.4 {
            "after WorldGenGroundBush/a(Set<BlockPosition>, VirtualLevelWritable, Random, BlockPosition, StructureBoundingBox)/if [1/3]",
            //?} else if >= 1.13.2 {
            /*"after WorldGenGroundBush/a(Set<BlockPosition>, GeneratorAccess, Random, BlockPosition)/if [1/3]",
            *///?} else {
            /*"after WorldGenGroundBush/generate(World, Random, BlockPosition)/if [1/3]",
            *///?}
            """
                // CraftBukkit end

        """);
    }
}
